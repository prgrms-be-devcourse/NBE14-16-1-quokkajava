package com.cafeproject.domain.order.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import com.cafeproject.domain.order.entity.OrderItem;

import static com.cafeproject.domain.order.dto.OrderValidationMessage.*;

// 주문 요청의 items[] 한 줄: 어떤 상품을 몇 개
// int 대신 Long/Integer: 값을 안 보내면 0이 아니라 null이 되어 "필수입니다" 메시지가 정확히 나간다
public record OrderItemRequest(
        @NotNull(message = PRODUCT_ID_REQUIRED)
        Long productId,

        @NotNull(message = QUANTITY_REQUIRED)
        @Positive(message = QUANTITY_POSITIVE)
        @Max(value = OrderItem.MAX_QUANTITY, message = QUANTITY_MAX)
        Integer quantity
) {
}
