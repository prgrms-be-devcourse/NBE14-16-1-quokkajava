package com.cafeproject.global.rsData;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

// 목록 API의 공용 페이지 응답 (#206 형식, 상품 목록 #200·#201에서 먼저 사용)
// Spring의 Page를 그대로 내보내지 않고 필요한 값만 담는다: 응답 형태를 우리가 정하고 유지하기 위함
// page는 0부터 센다 (Spring 표준). 화면 주소의 1페이지 = page 0
public record PageDto<T>(
        List<T> content,
        int page,
        int size,
        long totalElements, // Page.getTotalElements()의 반환형이 long
        int totalPages
) {
    // 이미 응답 DTO로 바꾼 Page
    public static <T> PageDto<T> from(Page<T> page) {
        return from(page, Function.identity());
    }

    // 엔티티 Page → 응답 DTO로 바꾸면서
    public static <E, T> PageDto<T> from(Page<E> page, Function<E, T> mapper) {
        return new PageDto<>(
                page.getContent().stream().map(mapper).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
