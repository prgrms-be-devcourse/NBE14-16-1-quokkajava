package com.cafeproject.domain.order.controller;

import com.cafeproject.domain.order.dto.OrderResponse;
import com.cafeproject.domain.order.entity.Order;
import com.cafeproject.domain.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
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
    @Transactional(readOnly = true)
    @Operation(summary = "다건 조회")
    public List<OrderResponse> getItems(){
        List<Order> items = orderService.findAll();

        return items
                .stream()
                .map(OrderResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    @Operation(summary = "단건 조회")
    public OrderResponse getItem(@PathVariable long id){
        Order order = orderService.findById(id).get();

        return OrderResponse.from(order);
    }
}