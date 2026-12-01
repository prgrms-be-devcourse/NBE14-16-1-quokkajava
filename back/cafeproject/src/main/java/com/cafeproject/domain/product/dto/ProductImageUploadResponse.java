package com.cafeproject.domain.product.dto;

// 상품 이미지 업로드 응답: url을 그대로 상품 등록·수정의 imageUrl로 보내면 된다
public record ProductImageUploadResponse(
        String url
) {
}
