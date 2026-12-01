package com.cafeproject.domain.product.dto;

public final class ProductValidationMessage {
    public static final String NAME_REQUIRED = "상품명은 필수입니다.";
    public static final String NAME_NOT_BLANK = "상품명은 공백일 수 없습니다.";
    public static final String ORIGIN_SIZE = "원산지는 255자 이하여야 합니다.";
    public static final String DESCRIPTION_SIZE = "설명은 255자 이하여야 합니다.";
    public static final String IMAGE_URL_INVALID = "http(s) 주소 또는 /로 시작하는 경로여야 합니다.";
    public static final String PRICE_REQUIRED = "가격은 필수입니다.";
    public static final String PRICE_POSITIVE_OR_ZERO = "가격은 0 이상이어야 합니다.";
    public static final String ON_SALE_REQUIRED = "판매 여부(onSale)는 필수입니다.";

    // 이미지 URL 형식: 생성·수정 요청 DTO에서 함께 사용
    // - http(s)://호스트... : 외부 이미지 주소
    // - /경로 : 프론트가 제공하는 이미지 (public/images, 업로드한 /uploads)
    // 공백은 허용하지 않고, //로 시작하는 주소(다른 사이트를 가리킴)도 막는다
    public static final String IMAGE_URL_REGEXP = "^(https?://[^\\s/]+\\S*|/[^\\s/]\\S*)$";

    private ProductValidationMessage() {}
}