package com.cafeproject.domain.order.controller;

import com.cafeproject.domain.order.dto.OrderResponse;
import com.cafeproject.domain.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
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

    @GetMapping
    @Operation(summary = "다건 조회")
    public List<OrderResponse> getItems(){
        return orderService.getAdminOrders();
    }

    @GetMapping("/{id}")
    @Operation(summary = "단건 조회")
    public OrderResponse getItem(@PathVariable long id){
        return orderService.getOrder(id);
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    @Operation(summary = "단건 조회")
    public OrderResponse getItem(@PathVariable long id){
        Order order = orderService.findById(id).get();

        return OrderResponse.from(order);
    }
}