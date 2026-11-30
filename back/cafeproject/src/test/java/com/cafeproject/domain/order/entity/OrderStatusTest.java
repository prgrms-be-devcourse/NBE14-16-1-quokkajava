package com.cafeproject.domain.order.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

// Spring 없이 도는 순수 단위 테스트: 상태 전이 규칙 5 x 5 = 25가지 조합을 모두 검증
class OrderStatusTest {

    @ParameterizedTest(name = "{0} → {1} : {2}")
    @DisplayName("주문 상태 전이 규칙")
    @CsvSource({
            // ORDERED: 준비 시작 또는 취소만 가능
            "ORDERED, ORDERED, false",
            "ORDERED, PREPARING, true",
            "ORDERED, SHIPPING, false",
            "ORDERED, DELIVERED, false",
            "ORDERED, CANCELED, true",
            // PREPARING: 배송 시작 또는 (관리자) 취소만 가능
            "PREPARING, ORDERED, false",
            "PREPARING, PREPARING, false",
            "PREPARING, SHIPPING, true",
            "PREPARING, DELIVERED, false",
            "PREPARING, CANCELED, true",
            // SHIPPING: 배송 완료만 가능, 취소 불가
            "SHIPPING, ORDERED, false",
            "SHIPPING, PREPARING, false",
            "SHIPPING, SHIPPING, false",
            "SHIPPING, DELIVERED, true",
            "SHIPPING, CANCELED, false",
            // DELIVERED: 최종 상태
            "DELIVERED, ORDERED, false",
            "DELIVERED, PREPARING, false",
            "DELIVERED, SHIPPING, false",
            "DELIVERED, DELIVERED, false",
            "DELIVERED, CANCELED, false",
            // CANCELED: 최종 상태
            "CANCELED, ORDERED, false",
            "CANCELED, PREPARING, false",
            "CANCELED, SHIPPING, false",
            "CANCELED, DELIVERED, false",
            "CANCELED, CANCELED, false"
    })
    void canStatusBeChanged(OrderStatus current, OrderStatus next, boolean expected) {
        assertThat(current.canStatusBeChanged(next)).isEqualTo(expected);
    }
}
