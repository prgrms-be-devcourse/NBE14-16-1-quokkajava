package com.cafeproject.domain.order.event;

import java.time.LocalDate;

// 주문 완료 이벤트: 주문이 DB에 커밋된 뒤 알림(관리자 SSE, Discord)이 구독한다
// 엔티티 대신 필요한 값만 담는다 → 트랜잭션 밖(다른 스레드)에서 써도 안전 (LAZY 로딩 문제 없음)
public record OrderCreatedEvent(
        Long orderId,
        String email,
        String address,
        int totalPrice,
        LocalDate deliveryDate,
        boolean merged // true: 기존 주문에 합쳐짐, false: 새 주문
) {
}
