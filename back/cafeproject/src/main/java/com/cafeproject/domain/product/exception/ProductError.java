package com.cafeproject.domain.product.exception;

import com.cafeproject.global.globalExceptionHandler.ErrorType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ProductError implements ErrorType {
    NOT_FOUND(HttpStatus.NOT_FOUND, "201", "요청한 상품을 찾을 수 없습니다."),
    // 상품 이미지 업로드 (#188)
    IMAGE_REQUIRED(HttpStatus.BAD_REQUEST, "202", "이미지 파일을 보내 주세요."),
    IMAGE_TYPE_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "203", "PNG, JPG, WEBP, GIF 이미지만 올릴 수 있습니다."),
    IMAGE_TOO_LARGE(HttpStatus.BAD_REQUEST, "204", "이미지는 5MB 이하만 올릴 수 있습니다."),
    IMAGE_IN_USE(HttpStatus.CONFLICT, "205", "상품이 사용 중인 이미지는 지울 수 없습니다."),
    IMAGE_NOT_FOUND(HttpStatus.NOT_FOUND, "206", "요청한 이미지를 찾을 수 없습니다.");

    private final HttpStatus status;
    private final String code;
    private final String message;
}