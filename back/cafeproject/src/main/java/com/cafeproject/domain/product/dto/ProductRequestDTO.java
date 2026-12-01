package com.cafeproject.domain.product.dto;

import jakarta.validation.constraints.*;

import com.cafeproject.domain.product.validation.ImageUrl;

import static com.cafeproject.domain.product.dto.ProductValidationMessage.*;

public record ProductRequestDTO(
        @NotBlank(message = NAME_REQUIRED)
        String name,

        @Size(max = 255, message = ORIGIN_SIZE)
        String origin,

        @Size(max = 255, message = DESCRIPTION_SIZE)
        String description,

        @ImageUrl
        @Size(max = IMAGE_URL_MAX_LENGTH, message = IMAGE_URL_SIZE)
        String imageUrl,

        @NotNull(message = PRICE_REQUIRED)
        @PositiveOrZero(message = PRICE_POSITIVE_OR_ZERO)
        Integer price,

        Boolean onSale
) {
    // onSale을 보내지 않으면 판매 중(true)으로 생성
    public boolean onSaleOrDefault() {
        return onSale == null || onSale;
    }
}
