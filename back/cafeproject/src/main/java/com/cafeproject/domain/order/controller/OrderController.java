package com.cafeproject.domain.order.controller;

import com.cafeproject.domain.order.dto.OrderCreateRequest;
import com.cafeproject.domain.order.dto.OrderResponse;
import com.cafeproject.domain.order.service.OrderCreateFacade;
import com.cafeproject.domain.order.service.OrderService;
import com.cafeproject.global.rsData.RsData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderCreateFacade orderCreateFacade;

    // 내 주문 목록 조회 : GET/api/orders?email=
    @GetMapping
    public RsData<List<OrderResponse>>
    getMyOrders(@RequestParam @Email String email) {
        return new RsData<>(HttpStatus.OK, "내 주문 목록 조회 성공",
                orderService.getMyOrders(email));
    }

    // 주문 상세 조회 : GET/api/orders/{id}
    @GetMapping("/{id}")
    public RsData<OrderResponse> getOrder(@PathVariable Long id) {
        return new RsData<>(HttpStatus.OK, "주문 상세 조회 성공", orderService.getOrder(id));
    }

    // 주문 생성 : POST /api/orders (새 주문 201, 기존 주문에 합치면 200)
    @PostMapping
    public RsData<OrderResponse> createOrder(@RequestBody @Valid OrderCreateRequest request) {
        OrderResponse response = orderCreateFacade.createOrder(request);

        if (response.merged()) {
            return new RsData<>(HttpStatus.OK, "기존 주문에 상품을 추가했습니다.", response);
        }
        return new RsData<>(HttpStatus.CREATED, "주문이 생성되었습니다.", response);
    }
}
