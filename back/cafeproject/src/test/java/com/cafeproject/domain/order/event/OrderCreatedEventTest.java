package com.cafeproject.domain.order.event;

import com.cafeproject.domain.order.dto.OrderCreateRequest;
import com.cafeproject.domain.order.dto.OrderItemRequest;
import com.cafeproject.domain.order.dto.OrderResponse;
import com.cafeproject.domain.order.service.OrderService;
import com.cafeproject.domain.product.entity.Product;
import com.cafeproject.domain.product.repository.ProductRepository;
import com.cafeproject.global.globalExceptionHandler.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// #204 주문 완료 이벤트: 성공한 주문만 이벤트가 나가고, 실패한 주문은 나가지 않는다
// @RecordApplicationEvents: 테스트 동안 발행된 이벤트를 기록해 두었다가 확인할 수 있게 한다
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@RecordApplicationEvents
class OrderCreatedEventTest {

    private static final String EMAIL = "event@example.com";
    private static final String ADDRESS = "서울시 강남구 테헤란로 1";
    private static final String ZIPCODE = "06236";

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ApplicationEvents events;

    private Product onSale;  // 판매 중, 5000원
    private Product offSale; // 판매 중지

    @BeforeEach
    void setUp() {
        onSale = productRepository.save(Product.create("이벤트테스트 원두 A", null, null, null, 5000, true));
        offSale = productRepository.save(Product.create("이벤트테스트 원두 B", null, null, null, 6000, false));
    }

    @Test
    @DisplayName("새 주문이면 이벤트가 1번 나가고, 주문 정보와 merged: false가 담긴다")
    void publish_newOrder() {
        OrderResponse response = orderService.createOrder(request(item(onSale, 2)));

        List<OrderCreatedEvent> published = events.stream(OrderCreatedEvent.class).toList();
        assertThat(published).hasSize(1);

        OrderCreatedEvent event = published.get(0);
        assertThat(event.orderId()).isEqualTo(response.orderId());
        assertThat(event.email()).isEqualTo(EMAIL);
        assertThat(event.address()).isEqualTo(ADDRESS);
        assertThat(event.totalPrice()).isEqualTo(5000 * 2);
        assertThat(event.merged()).isFalse();
    }

    @Test
    @DisplayName("기존 주문에 합쳐져도 이벤트가 나가고, 같은 주문 번호와 merged: true가 담긴다")
    void publish_mergedOrder() {
        OrderResponse first = orderService.createOrder(request(item(onSale, 1)));
        orderService.createOrder(request(item(onSale, 1)));

        List<OrderCreatedEvent> published = events.stream(OrderCreatedEvent.class).toList();
        assertThat(published).hasSize(2);
        assertThat(published.get(1).orderId()).isEqualTo(first.orderId());
        assertThat(published.get(1).merged()).isTrue();
        assertThat(published.get(1).totalPrice()).isEqualTo(5000 * 2); // 합친 뒤 총액
    }

    @Test
    @DisplayName("판매 중지 상품이 섞여 주문이 실패하면 이벤트가 나가지 않는다")
    void notPublish_whenOrderFails() {
        assertThatThrownBy(() -> orderService.createOrder(request(item(onSale, 1), item(offSale, 1))))
                .isInstanceOf(BusinessException.class);

        assertThat(events.stream(OrderCreatedEvent.class)).isEmpty();
    }

    // ===== 도우미 =====

    private OrderCreateRequest request(OrderItemRequest... items) {
        return new OrderCreateRequest(EMAIL, ADDRESS, ZIPCODE, List.of(items));
    }

    private OrderItemRequest item(Product product, int quantity) {
        return new OrderItemRequest(product.getId(), quantity);
    }
}
