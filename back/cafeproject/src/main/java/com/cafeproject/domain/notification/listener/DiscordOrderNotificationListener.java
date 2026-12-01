package com.cafeproject.domain.notification.listener;

import com.cafeproject.domain.order.event.OrderCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.client.RestClient;

import java.time.format.DateTimeFormatter;
import java.util.Map;

// 주문 완료 이벤트(#204) → Discord Webhook 알림 (#222)
// 주문 처리와 알림 발송을 분리: 주문 코드는 이 클래스를 모르고, 알림이 느리거나 실패해도 주문은 영향 없음
@Slf4j
@Component
public class DiscordOrderNotificationListener {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("M월 d일");

    private final RestClient restClient;
    private final String webhookUrl;

    // 스프링이 만드는 생성자: RestClient.Builder 빈이 있으면 쓰고, 없으면 기본 builder를 만든다
    // (이 프로젝트의 Spring Boot 4 설정에는 RestClient.Builder 빈이 없다)
    @Autowired
    public DiscordOrderNotificationListener(
            ObjectProvider<RestClient.Builder> restClientBuilder,
            @Value("${app.discord.webhook-url:}") String webhookUrl) {
        this(restClientBuilder.getIfAvailable(RestClient::builder), webhookUrl);
    }

    // 테스트용: 가짜 Discord 서버에 묶인 builder를 직접 넣는다
    DiscordOrderNotificationListener(RestClient.Builder restClientBuilder, String webhookUrl) {
        this.restClient = restClientBuilder.build();
        this.webhookUrl = webhookUrl;
    }

    // AFTER_COMMIT: 저장된 주문만 / @Async: 알림 스레드(notify-)에서 → 주문 응답이 Discord를 기다리지 않음
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderCreated(OrderCreatedEvent event) {
        if (webhookUrl == null || webhookUrl.isBlank()) {
            return; // 주소가 없으면 보내지 않는다 (로컬·테스트)
        }
        try {
            restClient.post()
                    .uri(webhookUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("content", message(event)))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            // 알림 실패는 로그만 남긴다 (주문은 이미 커밋됨). 주소가 로그에 남지 않게 주문 번호만 적는다
            log.warn("Discord 주문 알림 실패 orderId={}: {}", event.orderId(), e.getMessage());
        }
    }

    // 예) 🛒 새 주문 #33 | order@example.com | 10,000원 | 12월 2일 배송
    static String message(OrderCreatedEvent e) {
        return "%s #%d | %s | %,d원 | %s 배송".formatted(
                e.merged() ? "🔁 기존 주문에 합쳐짐" : "🛒 새 주문",
                e.orderId(), e.email(), e.totalPrice(), e.deliveryDate().format(DATE));
    }
}
