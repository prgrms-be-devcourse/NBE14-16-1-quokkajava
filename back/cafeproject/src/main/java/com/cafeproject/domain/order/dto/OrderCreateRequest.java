package com.cafeproject.domain.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

import static com.cafeproject.domain.order.dto.OrderValidationMessage.*;

// 주문 생성 요청 POST /api/orders (명세서 #21 2-1, #31 결정으로 paymentMethod 제외)
// 형식 검사만 여기서 하고, 상품 존재·판매 여부는 DB를 봐야 하므로 서비스에서 검사한다
public record OrderCreateRequest(
        @NotBlank(message = EMAIL_REQUIRED)
        @Email(message = EMAIL_INVALID)
        @Size(max = 100, message = EMAIL_SIZE)
        String email,

        @NotBlank(message = ADDRESS_REQUIRED)
        @Size(max = 200, message = ADDRESS_SIZE)
        String address,

        @NotBlank(message = ZIPCODE_REQUIRED)
        @Pattern(regexp = "\\d{5}", message = ZIPCODE_INVALID)
        String zipcode,

        // @Valid가 있어야 리스트 안의 각 OrderItemRequest도 검사한다 (없으면 quantity: 0도 통과)
        @NotEmpty(message = ITEMS_REQUIRED)
        List<@Valid OrderItemRequest> items
) {
}
