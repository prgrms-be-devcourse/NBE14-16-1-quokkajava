package com.cafeproject.domain.notification.listener;

import com.cafeproject.domain.notification.service.AdminNotificationService;
import com.cafeproject.domain.order.dto.OrderCreateRequest;
import com.cafeproject.domain.order.dto.OrderItemRequest;
import com.cafeproject.domain.order.dto.OrderResponse;
import com.cafeproject.domain.order.event.OrderCreatedEvent;
import com.cafeproject.domain.order.repository.OrderRepository;
import com.cafeproject.domain.order.service.OrderService;
import com.cafeproject.domain.product.entity.Product;
import com.cafeproject.domain.product.repository.ProductRepository;
import com.cafeproject.global.globalExceptionHandler.BusinessException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

// #209 주문 완료 → 관리자 실시간 알림
// AFTER_COMMIT 리스너는 커밋이 되어야 실행된다 → 이 테스트는 @Transactional(롤백)을 쓰지 않고, 만든 데이터를 직접 지운다
// @Async라 다른 스레드에서 실행된다 → timeout()으로 잠시 기다리며 확인한다
@SpringBootTest
@ActiveProfiles("test")
class AdminOrderNotificationListenerTest {

    private static final String EMAIL = "sse-listener@example.com";

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    // 실제 SSE 전송 대신 "불렸는지"만 기록하는 가짜
    @MockitoBean
    private AdminNotificationService adminNotificationService;

    private Product onSale;
    private Product offSale;
    private final List<Long> createdOrderIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        onSale = productRepository.save(Product.create("알림테스트 원두 A", null, null, null, 5000, true));
        offSale = productRepository.save(Product.create("알림테스트 원두 B", null, null, null, 6000, false));
    }

    @AfterEach
    void tearDown() {
        orderRepository.deleteAllById(createdOrderIds); // 주문 상품은 cascade로 함께 삭제
        productRepository.deleteAll(List.of(onSale, offSale));
    }

    @Test
    @DisplayName("주문이 커밋되면 관리자에게 order-created 이름으로 주문 정보가 전송된다")
    void sendToAdmins_afterCommit() {
        OrderResponse response = orderService.createOrder(request(item(onSale, 2)));
        createdOrderIds.add(response.orderId());

        ArgumentCaptor<Object> data = ArgumentCaptor.forClass(Object.class);
        verify(adminNotificationService, timeout(2000))
                .sendToAll(eq(AdminOrderNotificationListener.EVENT_NAME), data.capture());

        OrderCreatedEvent event = (OrderCreatedEvent) data.getValue();
        assertThat(event.orderId()).isEqualTo(response.orderId());
        assertThat(event.totalPrice()).isEqualTo(5000 * 2);
        assertThat(event.merged()).isFalse();
    }

    @Test
    @DisplayName("주문이 실패(롤백)하면 관리자에게 아무것도 전송되지 않는다")
    void notSend_whenOrderFails() {
        assertThatThrownBy(() -> orderService.createOrder(request(item(onSale, 1), item(offSale, 1))))
                .isInstanceOf(BusinessException.class);

        // 비동기라 잠시 기다린 뒤에도 한 번도 불리지 않았는지 확인
        verify(adminNotificationService, after(500).never()).sendToAll(anyString(), any());
    }

    // ===== 도우미 =====

    private OrderCreateRequest request(OrderItemRequest... items) {
        return new OrderCreateRequest(EMAIL, "서울시 강남구 테헤란로 1", "06236", List.of(items));
    }

    private OrderItemRequest item(Product product, int quantity) {
        return new OrderItemRequest(product.getId(), quantity);
    }
}
