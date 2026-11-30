package com.cafeproject.domain.order.service;

import com.cafeproject.domain.order.dto.OrderCreateRequest;
import com.cafeproject.domain.order.dto.OrderResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

/**
 * 주문 생성 진입점: 동시 주문 충돌 시 한 번 다시 시도한다
 *
 * 같은 이메일로 주문 두 건이 거의 동시에 들어오면 둘 다 "합칠 주문 없음"으로 보고 새 주문을 만들려 한다.
 * 이때 orders.merge_key 유니크 제약 때문에 늦은 쪽 저장이 실패(DataIntegrityViolationException)하고,
 * 그 트랜잭션은 통째로 롤백된다. 새 트랜잭션으로 다시 시도하면 먼저 만들어진 주문을 찾아 합친다.
 *
 * 재시도는 OrderService.createOrder(@Transactional)를 밖에서 다시 불러야 새 트랜잭션이 열리므로 별도 클래스로 둔다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCreateFacade {
    private final OrderService orderService;

    public OrderResponse createOrder(OrderCreateRequest request) {
        try {
            return orderService.createOrder(request);
        } catch (DataIntegrityViolationException e) {
            log.info("동시 주문 충돌로 주문 생성을 다시 시도합니다. email={}", request.email());
            return orderService.createOrder(request);
        }
    }
}
