package com.cafeproject.domain.product.entity;

import com.cafeproject.global.jpa.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnDefault;

// 값 변경은 setter 대신 create / update / changeOnSale 도메인 메서드로만 한다
@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product extends BaseEntity {
    @Column(nullable = false)
    private String name;

    @Column(nullable = true, length = 255)
    private String origin;

    @Column(nullable = true, length = 255)
    private String description;

    @Column(nullable = true)
    private String imageUrl;

    @Column(nullable = false)
    private int price;

    @ColumnDefault("true")
    @Column(nullable = false)
    private boolean onSale = true;

    // 새 상품 생성
    public static Product create(String name, String origin, String description,
                                 String imageUrl, int price, boolean onSale) {
        Product product = new Product();
        product.name = name;
        product.origin = origin;
        product.description = description;
        product.imageUrl = imageUrl;
        product.price = price;
        product.onSale = onSale;
        return product;
    }

    /**
     * 상품 수정 (#157 규칙)
     * - null(안 보낸 값)이면 기존 값 유지
     * - 가격 0원도 반영 (음수는 요청 검증에서 차단)
     * - 선택 필드(origin, description, imageUrl)는 빈 문자열이면 비움(null)
     * - name의 공백 여부는 요청 검증에서 막으므로 여기선 null 여부만 확인
     */
    public void update(String name, String origin, String description,
                       String imageUrl, Integer price, Boolean onSale) {
        if (name != null) {
            this.name = name;
        }
        if (origin != null) {
            this.origin = emptyToNull(origin);
        }
        if (description != null) {
            this.description = emptyToNull(description);
        }
        if (imageUrl != null) {
            this.imageUrl = emptyToNull(imageUrl);
        }
        if (price != null) {
            this.price = price;
        }
        if (onSale != null) {
            this.onSale = onSale;
        }
    }

    // 판매 상태 변경
    public void changeOnSale(boolean onSale) {
        this.onSale = onSale;
    }

    // 생성 시 안 보낸 선택 필드가 null로 저장되는 것과 맞추기 위해 빈 문자열은 null로 저장
    private static String emptyToNull(String value) {
        return value.isBlank() ? null : value;
    }
}
