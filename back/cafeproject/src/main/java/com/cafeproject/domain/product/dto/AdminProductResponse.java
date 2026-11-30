package com.cafeproject.domain.product.dto;

import com.cafeproject.domain.product.entity.Product;

import java.time.LocalDateTime;

// 관리자용 상품 응답 (엔티티를 그대로 노출하지 않기 위함, 필드명은 기존 응답과 동일하게 유지)
public record AdminProductResponse(
        Long id,
        String name,
        String origin,
        String description,
        String imageUrl,
        int price,
        boolean onSale,
        LocalDateTime createDate,
        LocalDateTime modifyDate
) {
    public static AdminProductResponse from(Product product) {
        return new AdminProductResponse(
                product.getId(),
                product.getName(),
                product.getOrigin(),
                product.getDescription(),
                product.getImageUrl(),
                product.getPrice(),
                product.isOnSale(),
                product.getCreateDate(),
                product.getModifyDate()
        );
    }
}
