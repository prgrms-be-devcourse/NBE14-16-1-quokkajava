package com.cafeproject.global.page;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.function.Function;

// 목록 API의 페이지 응답 (#199)
// Spring의 Page를 그대로 내보내지 않고 필요한 값만 담는다: 응답 형태를 우리가 정하고 유지하기 위함
// page는 0부터 센다 (Spring 표준). 화면 주소의 1페이지 = page 0
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext
) {
    // 한 번에 요청할 수 있는 최대 개수
    public static final int MAX_SIZE = 100;

    public static <E, T> PageResponse<T> from(Page<E> page, Function<E, T> mapper) {
        return new PageResponse<>(
                page.getContent().stream().map(mapper).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext()
        );
    }

    // 요청 값 보정: page는 0 이상, size는 1~MAX_SIZE (범위를 벗어나면 에러 대신 가까운 값으로 맞춘다)
    public static PageRequest pageRequest(int page, int size, Sort sort) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_SIZE);
        return PageRequest.of(safePage, safeSize, sort);
    }
}
