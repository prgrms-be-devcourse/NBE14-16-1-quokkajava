package com.cafeproject.global.rsData;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

// 페이지 응답 공용 형식: RsData의 data에 담는다
// (상품 목록 GET은 팀 규칙대로 RsData 없이 PageDto를 그대로 반환한다)
public record PageDto<T>(
        List<T> content,
        int page,
        int size,
        long totalElements, // Page.getTotalElements()의 반환형이 long입니다
        int totalPages
) {
    public static <T> PageDto<T> from(Page<T> page) {
        return new PageDto<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    // 엔티티 Page → 응답 DTO로 바꾸면서 (상품 목록)
    public static <E, T> PageDto<T> from(Page<E> page, Function<E, T> mapper) {
        return from(page.map(mapper));
    }
}
