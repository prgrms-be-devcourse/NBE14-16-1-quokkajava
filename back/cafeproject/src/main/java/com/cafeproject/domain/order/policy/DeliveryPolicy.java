package com.cafeproject.domain.order.policy;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// 배송일 계산 규칙 (#12, #71): 14:00 전 주문은 당일 배송 그룹, 14:00부터는 다음 날 배송 그룹
// DB 없이 동작하는 순수 로직이라 단위 테스트(#113, #114)로 경계값을 검증한다.
@Component
public class DeliveryPolicy {

    // 당일 발송 마감 시각: 이 시각 "전"까지만 당일 (14:00:00 정각은 다음 날)
    public static final LocalTime CUTOFF = LocalTime.of(14, 0);

    // 현재 시각을 직접 부르지 않고 Clock을 주입받는다 → 테스트에서 원하는 시각으로 고정 가능
    private final Clock clock;

    public DeliveryPolicy(Clock clock) {
        this.clock = clock;
    }

    // 지금 주문하면 배송일은? (주문 생성, 배송 예정일 미리보기에서 사용)
    public LocalDate deliveryDateNow() {
        return deliveryDateOf(LocalDateTime.now(clock));
    }

    // 주어진 주문 시각의 배송일
    public LocalDate deliveryDateOf(LocalDateTime orderedAt) {
        LocalDate orderDate = orderedAt.toLocalDate();
        if (orderedAt.toLocalTime().isBefore(CUTOFF)) {
            return orderDate;
        }
        return orderDate.plusDays(1); // 월말·연말은 LocalDate가 알아서 넘겨 준다
    }
}
