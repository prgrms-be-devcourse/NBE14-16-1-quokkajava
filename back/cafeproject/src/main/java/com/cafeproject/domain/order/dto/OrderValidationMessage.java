package com.cafeproject.domain.order.dto;

// 주문 요청 검증 메시지 모음 (상품의 ProductValidationMessage와 같은 패턴)
public final class OrderValidationMessage {
    public static final String EMAIL_REQUIRED = "이메일은 필수입니다.";
    public static final String EMAIL_INVALID = "이메일 형식이 올바르지 않습니다.";
    public static final String EMAIL_SIZE = "이메일은 100자 이하여야 합니다.";
    public static final String ADDRESS_REQUIRED = "주소는 필수입니다.";
    public static final String ADDRESS_SIZE = "주소는 200자 이하여야 합니다.";
    public static final String ZIPCODE_REQUIRED = "우편번호는 필수입니다.";
    public static final String ZIPCODE_INVALID = "우편번호는 숫자 5자리여야 합니다.";
    public static final String ITEMS_REQUIRED = "주문 상품은 1개 이상이어야 합니다.";
    public static final String PRODUCT_ID_REQUIRED = "상품 id는 필수입니다.";
    public static final String QUANTITY_REQUIRED = "수량은 필수입니다.";
    public static final String QUANTITY_POSITIVE = "수량은 1 이상이어야 합니다.";
    public static final String QUANTITY_MAX = "수량은 999개 이하여야 합니다.";

    private OrderValidationMessage() {}
}
