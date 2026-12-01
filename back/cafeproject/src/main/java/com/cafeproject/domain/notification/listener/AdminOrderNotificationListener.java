package com.cafeproject.domain.notification.listener;

import com.cafeproject.domain.notification.service.AdminNotificationService;
import com.cafeproject.domain.order.event.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// 주문 완료 이벤트(#204) → 연결된 관리자 브라우저에 실시간 전송 (#209)
@Component
@RequiredArgsConstructor
public class AdminOrderNotificationListener {

    public static final String EVENT_NAME = "order-created"; // 프론트 EventSource가 이 이름으로 듣는다

    private final AdminNotificationService adminNotificationService;

    // AFTER_COMMIT: 주문이 DB에 확실히 저장된 뒤에만 (롤백된 주문은 알리지 않음)
    // @Async: 고객 주문 요청 스레드가 아니라 알림 스레드(notify-)에서 실행 → 주문 응답이 기다리지 않음
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderCreated(OrderCreatedEvent event) {
        adminNotificationService.sendToAll(EVENT_NAME, event);
    }
}
