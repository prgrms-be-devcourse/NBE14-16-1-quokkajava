package com.cafeproject.domain.order.controller;

import com.cafeproject.domain.order.dto.OrderPageDto;
import com.cafeproject.domain.order.dto.OrderResponse;
import com.cafeproject.domain.order.entity.OrderStatus;
import com.cafeproject.domain.order.service.OrderService;
import com.cafeproject.global.rsData.RsData;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class ApiAdminOrderController {
    private final OrderService orderService;

//    //관리자 주문 목록 조회
//    @GetMapping
//    @Operation(summary = "다건 조회")
//    public RsData<List<OrderResponse>> getItems(){
//        return new RsData<>(
//                HttpStatus.OK,
//                "주문 목록 조회 성공",
//                orderService.getAdminOrders()
//        );
//    }

    //관리자 주문 목록 조회(페이징)
    @GetMapping
    @Operation(summary = "다건 조회 페이징")
    public RsData<OrderPageDto> getItems(){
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


    //상태변경 req
    public record OrderModifyReqBody(
            @NotNull
            OrderStatus status
    ){}

    //관리자 주문 상태변경
    @PatchMapping("/{id}")
    @Operation(summary = "상태 변경")
    public RsData<OrderResponse> modifyStatus(
            @PathVariable long id,
            @RequestBody @Valid OrderModifyReqBody reqBody
    ){
        return new RsData<>(
                HttpStatus.OK,
                "주문 상태 변경 성공",
                orderService.changeStatus(id, reqBody.status())
        );
    }
}