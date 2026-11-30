package com.cafeproject.domain.order.service;

import com.cafeproject.domain.order.dto.OrderCreateRequest;
import com.cafeproject.domain.order.dto.OrderItemRequest;
import com.cafeproject.domain.order.entity.Order;
import com.cafeproject.domain.order.repository.OrderRepository;
import com.cafeproject.domain.product.entity.Product;
import com.cafeproject.domain.product.repository.ProductRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

// 같은 이메일로 새 주문 두 건이 동시에 들어와도 주문은 1건만 생기는지 확인
// 스레드마다 실제 트랜잭션이 커밋되어야 하므로 @Transactional(테스트 롤백)을 쓰지 않고 끝나면 직접 지운다
@SpringBootTest
@ActiveProfiles("test")
class OrderConcurrencyTest {
    private static final String EMAIL = "concurrent@example.com";

    @Autowired
    private OrderCreateFacade orderCreateFacade;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private Product product;

    @AfterEach
    void cleanUp() {
        orderRepository.deleteAll(orderRepository.findAllByEmailOrderByDeliveryDateDesc(EMAIL));
        if (product != null) {
            productRepository.delete(product);
        }
    }

    // 동시성 문제는 매번 재현되지 않으므로 여러 번 돌려 본다
    @RepeatedTest(5)
    @DisplayName("같은 이메일로 새 주문 2건이 동시에 들어오면 주문은 1건만 생기고 수량은 합쳐진다")
    void concurrentNewOrders_sameEmail_onlyOneOrder() throws Exception {
        product = productRepository.save(Product.create("동시성 테스트 원두", null, null, null, 5000, true));
        OrderCreateRequest request = new OrderCreateRequest(
                EMAIL, "서울시 강남구 테헤란로 1", "06236",
                List.of(new OrderItemRequest(product.getId(), 1)));

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        Future<?> first = pool.submit(() -> {
            start.await();
            return orderCreateFacade.createOrder(request);
        });
        Future<?> second = pool.submit(() -> {
            start.await();
            return orderCreateFacade.createOrder(request);
        });
        start.countDown();
        first.get();  // 예외가 났으면 여기서 테스트 실패
        second.get();
        pool.shutdown();

        transactionTemplate.executeWithoutResult(status -> {
            List<Order> orders = orderRepository.findAllByEmailOrderByDeliveryDateDesc(EMAIL);
            assertThat(orders).hasSize(1);
            assertThat(orders.getFirst().getItems()).hasSize(1);
            assertThat(orders.getFirst().getItems().getFirst().getQuantity()).isEqualTo(2);
            assertThat(orders.getFirst().getTotalPrice()).isEqualTo(10000);
        });
    }
}
