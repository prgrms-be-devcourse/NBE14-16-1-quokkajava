package com.cafeproject.domain.product.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import com.cafeproject.domain.product.validation.ImageUrl;

import static com.cafeproject.domain.product.dto.ProductValidationMessage.*;

// 관리자 상품 수정(PUT) 요청: null(안 보낸 필드)이면 기존 값 유지
public record ProductModifyRequestDTO(
        // 값을 보냈다면 공백만으로는 안 됨 (상품명은 필수 컬럼)
        @Nullable
        @Pattern(regexp = "(?s).*\\S.*", message = NAME_NOT_BLANK)
        String name,

        @Nullable
        @Size(max = 255, message = ORIGIN_SIZE)
        String origin,

        @Nullable
        @Size(max = 255, message = DESCRIPTION_SIZE)
        String description,

        @Nullable
        @ImageUrl
        @Size(max = IMAGE_URL_MAX_LENGTH, message = IMAGE_URL_SIZE)
        String imageUrl,

        @Nullable
        @PositiveOrZero(message = PRICE_POSITIVE_OR_ZERO)
        Integer price,

        @Nullable
        Boolean onSale
) {
}
