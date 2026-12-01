package com.cafeproject.global.rsData;

import org.springframework.data.domain.Page;

import java.util.List;

// 페이지 응답 공용 형식: RsData의 data에 담는다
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
}
