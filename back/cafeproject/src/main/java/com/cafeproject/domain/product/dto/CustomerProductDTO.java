package com.cafeproject.domain.product.dto;

import com.cafeproject.domain.product.entity.Product;

// 고객용 상품 응답 (응답 전용이라 검증 애너테이션 없음)
public record CustomerProductDTO(
        Long id,
        String name,
        String origin,
        String description,
        String imageUrl,
        Integer price
) {
    public CustomerProductDTO(Product product) {
        this(
                product.getId(),
                product.getName(),
                product.getOrigin(),
                product.getDescription(),
                product.getImageUrl(),
                product.getPrice()
        );
    }
}
