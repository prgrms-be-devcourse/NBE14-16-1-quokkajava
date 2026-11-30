package com.cafeproject.domain.product.dto;

import jakarta.validation.constraints.NotNull;

import static com.cafeproject.domain.product.dto.ProductValidationMessage.ON_SALE_REQUIRED;

// 관리자 판매 상태 변경(PATCH) 요청
public record ProductOnSaleRequestDTO(
        @NotNull(message = ON_SALE_REQUIRED)
        Boolean onSale
) {
}
