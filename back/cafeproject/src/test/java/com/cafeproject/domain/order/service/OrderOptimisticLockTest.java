package com.cafeproject.domain.order.service;

import com.cafeproject.domain.order.dto.OrderCreateRequest;
import com.cafeproject.domain.order.dto.OrderItemRequest;
import com.cafeproject.domain.order.entity.Order;
import com.cafeproject.domain.order.repository.OrderRepository;
import com.cafeproject.domain.product.entity.Product;
import com.cafeproject.domain.product.repository.ProductRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

// 이미 있는 주문에 여러 요청이 동시에 합쳐질 때 수량이 덮어써지지(lost update) 않는지 확인
// 실패한 요청은 낙관적 락 예외로 끝나야 하고, 성공한 요청 수만큼만 정확히 수량이 늘어야 한다
@SpringBootTest
@ActiveProfiles("test")
class OrderOptimisticLockTest {
    private static final String EMAIL = "lock@example.com";
    private static final int THREADS = 8;

    @Autowired
    private OrderService orderService;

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

    @Test
    @DisplayName("같은 주문에 동시에 합쳐도 성공한 요청 수만큼만 수량이 늘고, 나머지는 낙관적 락 예외")
    void concurrentMerges_noLostUpdate() throws Exception {
        product = productRepository.save(Product.create("락 테스트 원두", null, null, null, 5000, true));
        OrderCreateRequest request = new OrderCreateRequest(
                EMAIL, "서울시 강남구 테헤란로 1", "06236",
                List.of(new OrderItemRequest(product.getId(), 1)));
        orderService.createOrder(request); // 먼저 주문 1건 (수량 1)

        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < THREADS; i++) {
            futures.add(pool.submit(() -> {
                start.await();
                return orderService.createOrder(request); // 모두 위 주문에 합쳐지려는 요청
            }));
        }
        start.countDown();

        int succeeded = 0;
        for (Future<?> future : futures) {
            try {
                future.get();
                succeeded++;
            } catch (ExecutionException e) {
                assertThat(e.getCause()).isInstanceOf(ObjectOptimisticLockingFailureException.class);
            }
        }
        pool.shutdown();

        int expectedQuantity = 1 + succeeded;
        transactionTemplate.executeWithoutResult(status -> {
            List<Order> orders = orderRepository.findAllByEmailOrderByDeliveryDateDesc(EMAIL);
            assertThat(orders).hasSize(1);
            assertThat(orders.getFirst().getItems().getFirst().getQuantity()).isEqualTo(expectedQuantity);
            assertThat(orders.getFirst().getTotalPrice()).isEqualTo(5000 * expectedQuantity);
        });
    }
}
