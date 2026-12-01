package com.cafeproject.domain.product.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static com.cafeproject.domain.product.dto.ProductValidationMessage.IMAGE_URL_INVALID;

/**
 * 상품 이미지 주소 검증. 규칙은 {@link ImageUrlValidator} 참고. null(안 보냄)은 통과한다.
 */
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ImageUrlValidator.class)
public @interface ImageUrl {
    String message() default IMAGE_URL_INVALID;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
