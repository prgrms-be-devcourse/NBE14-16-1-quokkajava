package com.cafeproject.domain.order.exception;

import com.cafeproject.global.globalExceptionHandler.ErrorType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum OrderError implements ErrorType {
    ORDER_NOT_FOUND(HttpStatus.NOT_FOUND, "101", "주문을 찾을 수 없습니다."),
    INVALID_STATUS_TRANSITION(HttpStatus.CONFLICT, "102", "허용되지 않은 주문 상태 변경입니다."),
    PRODUCT_NOT_ON_SALE(HttpStatus.BAD_REQUEST, "103", "판매 중지된 상품은 주문할 수 없습니다."),
    QUANTITY_LIMIT_EXCEEDED(HttpStatus.BAD_REQUEST, "104", "한 상품은 한 주문에 999개까지 담을 수 있습니다."),
    TOTAL_PRICE_TOO_LARGE(HttpStatus.BAD_REQUEST, "105", "주문 금액이 너무 큽니다.");

    private final HttpStatus status;
    private final String code;
    private final String message;
}
