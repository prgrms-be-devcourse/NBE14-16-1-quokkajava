package com.cafeproject.domain.order.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record OrderPageDto (
        List<OrderResponse> content,
        int page,
        int size,
        long totalElements, // Page.getTotalElements()의 반환형이 long입니다
        int totalPages
){
    public static OrderPageDto from(Page<OrderResponse> page){
        return new  OrderPageDto(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}
