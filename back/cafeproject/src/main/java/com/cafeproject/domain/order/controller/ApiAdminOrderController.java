package com.cafeproject.domain.order.controller;

import com.cafeproject.domain.order.dto.OrderResponse;
import com.cafeproject.domain.order.service.OrderService;
import com.cafeproject.global.rsData.RsData;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class ApiAdminOrderController {
    private final OrderService orderService;

    //관리자 주문 목록 조회
    @GetMapping
    @Operation(summary = "다건 조회")
    public RsData<List<OrderResponse>> getItems(){
        return new RsData<>(
                HttpStatus.OK,
                "주문 목록 조회 성공",
                orderService.getAdminOrders()
        );
    }

    //관리자 주문 상세 조회
    @GetMapping("/{id}")
    @Operation(summary = "단건 조회")
    public RsData<OrderResponse> getItem(@PathVariable long id){
        return new RsData<>(
                HttpStatus.OK,
                "주문 상세 조회 성공",
                orderService.getOrder(id)
        );
    }
}