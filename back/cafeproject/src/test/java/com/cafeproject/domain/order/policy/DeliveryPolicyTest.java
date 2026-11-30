package com.cafeproject.domain.order.policy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.assertThat;

// Spring 없이 도는 순수 단위 테스트: 빠르고, DB·서버 없이 규칙만 검증
class DeliveryPolicyTest {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final DeliveryPolicy policy = new DeliveryPolicy(Clock.system(SEOUL));

    @ParameterizedTest(name = "{0} 주문 → {1} 배송")
    @DisplayName("14시 전 주문은 당일, 14시부터는 다음 날 배송 그룹")
    @CsvSource({
            // 경계값 (#114)
            "2026-11-27T13:59:59, 2026-11-27",
            "2026-11-27T14:00:00, 2026-11-28",
            // 하루의 시작과 끝
            "2026-11-27T00:00:00, 2026-11-27",
            "2026-11-27T23:59:59, 2026-11-28",
            // 월말, 연말, 윤년
            "2026-11-30T15:00:00, 2026-12-01",
            "2026-12-31T14:00:00, 2027-01-01",
            "2028-02-28T14:30:00, 2028-02-29"
    })
    void deliveryDateOf(LocalDateTime orderedAt, LocalDate expected) {
        assertThat(policy.deliveryDateOf(orderedAt)).isEqualTo(expected);
    }

    @Test
    @DisplayName("deliveryDateNow는 주입받은 Clock의 현재 시각을 기준으로 계산한다")
    void deliveryDateNow_usesClock() {
        Clock fixed = Clock.fixed(
                ZonedDateTime.of(2026, 11, 27, 13, 0, 0, 0, SEOUL).toInstant(), SEOUL);

        DeliveryPolicy fixedPolicy = new DeliveryPolicy(fixed);

        assertThat(fixedPolicy.deliveryDateNow()).isEqualTo(LocalDate.of(2026, 11, 27));
    }

    @Test
    @DisplayName("서버가 UTC여도 한국 시간 기준으로 판단한다 (UTC 05:00 = 한국 14:00)")
    void deliveryDateNow_usesSeoulTime() {
        Clock utcFiveAm = Clock.fixed(
                ZonedDateTime.of(2026, 11, 27, 5, 0, 0, 0, ZoneId.of("UTC")).toInstant(), SEOUL);

        DeliveryPolicy fixedPolicy = new DeliveryPolicy(utcFiveAm);

        assertThat(fixedPolicy.deliveryDateNow()).isEqualTo(LocalDate.of(2026, 11, 28));
    }
}
