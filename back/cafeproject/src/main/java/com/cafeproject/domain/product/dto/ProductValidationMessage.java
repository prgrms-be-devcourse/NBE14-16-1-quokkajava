package com.cafeproject.domain.product.dto;

public final class ProductValidationMessage {
    public static final String NAME_REQUIRED = "상품명은 필수입니다.";
    public static final String NAME_NOT_BLANK = "상품명은 공백일 수 없습니다.";
    public static final String ORIGIN_SIZE = "원산지는 255자 이하여야 합니다.";
    public static final String DESCRIPTION_SIZE = "설명은 255자 이하여야 합니다.";
    public static final String IMAGE_URL_INVALID = "허용되지 않은 이미지 주소입니다. 이미지를 업로드하거나 /images/ 경로를 입력하세요.";
    public static final String IMAGE_URL_SIZE = "이미지 주소는 255자 이하여야 합니다.";
    public static final String PRICE_REQUIRED = "가격은 필수입니다.";
    public static final String PRICE_POSITIVE_OR_ZERO = "가격은 0 이상이어야 합니다.";
    public static final String ON_SALE_REQUIRED = "판매 여부(onSale)는 필수입니다.";

    // 이미지 주소 규칙은 domain/product/validation/ImageUrlValidator (@ImageUrl)
    // 외부 이미지 허용 목록은 application.yaml 의 app.image.allowed-url-prefixes 한 곳에서만 관리한다
    public static final int IMAGE_URL_MAX_LENGTH = 255; // product.image_url 컬럼 길이

    private ProductValidationMessage() {}
}