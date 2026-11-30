package com.cafeproject.global.globalExceptionHandler;

import com.cafeproject.global.rsData.RsData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;


@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 직접 던진 비즈니스 예외
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<RsData<Void>> handleBusiness(BusinessException e) {
        return toResponse(e.getError());
    }

    // @Valid 검증 실패 (MethodArgumentNotValidException 포함)
    @ExceptionHandler(BindException.class)
    public ResponseEntity<RsData<List<FieldErrorDetail>>> handleValidation(BindException e) {
        List<FieldErrorDetail> errors = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fe -> new FieldErrorDetail(fe.getField(), fe.getDefaultMessage()))
                .toList();

        com.cafeproject.global.globalExceptionHandler.ErrorType errorCode = CommonError.INVALID_INPUT_VALUE;
        return ResponseEntity
                .status(errorCode.getStatus())
                .body(RsData.fail(errorCode, errors));
    }

    // 요청 본문을 읽을 수 없음 (본문 없음, JSON 문법 오류, 필드 타입 불일치 등)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RsData<Void>> handleNotReadable(HttpMessageNotReadableException e) {
        return toResponse(CommonError.INVALID_INPUT_VALUE);
    }

    // 필수 쿼리 파라미터 누락
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<RsData<Void>> handleMissingParam(MissingServletRequestParameterException e) {
        return toResponse(CommonError.MISSING_PARAMETER);
    }

    // @RequestParam, @PathVariable 검증 실패 (예: @Email, @NotBlank)
    // @Valid 실패와 같은 형식으로 어떤 파라미터가 왜 틀렸는지 data에 담는다 (#162)
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<RsData<List<FieldErrorDetail>>>
    handleMethodValidation(HandlerMethodValidationException e) {
        List<FieldErrorDetail> errors = e.getParameterValidationResults()
                .stream()
                .flatMap(result -> result.getResolvableErrors().stream()
                        .map(error -> new FieldErrorDetail(
                                result.getMethodParameter().getParameterName(),
                                error.getDefaultMessage())))
                .toList();

        ErrorType errorCode = CommonError.INVALID_INPUT_VALUE;
        return ResponseEntity
                .status(errorCode.getStatus())
                .body(RsData.fail(errorCode, errors));
    }

    // 타입 불일치 (예: /api/orders/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<RsData<Void>>
    handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return toResponse(CommonError.INVALID_TYPE_VALUE);
    }

    // 지원하지 않는 HTTP 메서드
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<RsData<Void>> handleMethod(HttpRequestMethodNotSupportedException e) {
        return toResponse(CommonError.METHOD_NOT_ALLOWED);
    }

    // 존재하지 않는 URL (Spring Boot 3.2+)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<RsData<Void>> handleNoResource(NoResourceFoundException e) {
        return toResponse(CommonError.NOT_FOUND);
    }

    // 동시 요청 충돌: 409로 알려서 클라이언트가 다시 시도할 수 있게 한다 (500이 아니라)
    // - DataIntegrityViolationException: 유니크 제약 위반 등 (예: 같은 주문 상품 줄이 동시에 생김)
    // - OptimisticLockingFailureException: 같은 데이터를 다른 요청이 먼저 고침 (@Version)
    // - IncorrectResultSizeDataAccessException: 1건이어야 할 조회가 여러 건 (동시 생성으로 중복된 경우)
    @ExceptionHandler({
            DataIntegrityViolationException.class,
            OptimisticLockingFailureException.class,
            IncorrectResultSizeDataAccessException.class
    })
    public ResponseEntity<RsData<Void>> handleConflict(Exception e) {
        log.warn("동시 요청 충돌: {}", e.getClass().getSimpleName(), e);
        return toResponse(CommonError.CONFLICT);
    }

    // 그 외 예상하지 못한 모든 예외
    @ExceptionHandler(Exception.class)
    public ResponseEntity<RsData<Void>> handleUnknown(Exception e) {
        // 원인 추적용: 응답에는 내부 정보를 숨기고 서버 로그에만 스택트레이스를 남긴다
        log.error("Unhandled exception", e);
        return toResponse(CommonError.INTERNAL_SERVER_ERROR);
    }


    private ResponseEntity<RsData<Void>> toResponse(ErrorType error) {
        return ResponseEntity
                .status(error.getStatus())
                .body(RsData.fail(error));
    }

    public record FieldErrorDetail(String field, String reason) {}
}