package com.cafeproject.global.globalExceptionHandler;

import com.cafeproject.global.rsData.RsData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

// 동시 요청 충돌 예외가 500이 아니라 409(code 7)로 응답되는지 확인
class GlobalExceptionHandlerConflictTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    static Stream<Exception> conflictExceptions() {
        return Stream.of(
                new DataIntegrityViolationException("unique constraint"),
                new ObjectOptimisticLockingFailureException("Order", 1L),
                new IncorrectResultSizeDataAccessException(1, 2)
        );
    }

    @ParameterizedTest
    @MethodSource("conflictExceptions")
    @DisplayName("동시성·제약 위반 예외는 409, code 7")
    void conflict(Exception e) {
        ResponseEntity<RsData<Void>> response = handler.handleConflict(e);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().getCode()).isEqualTo("7");
    }
}
