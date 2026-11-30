package com.cafeproject.domain.order.service;

import com.cafeproject.domain.order.dto.OrderResponse;
import com.cafeproject.domain.order.entity.Order;
import com.cafeproject.domain.order.entity.OrderStatus;
import com.cafeproject.domain.order.exception.OrderError;
import com.cafeproject.domain.order.repository.OrderRepository;
import com.cafeproject.global.globalExceptionHandler.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    // 내 주문 목록 조회
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String email) {
        return orderRepository.findAllByEmailOrderByDeliveryDateDesc(email).stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long id) {
        Order order = orderRepository.findWithItemsById(id).orElseThrow(() ->
                new BusinessException(OrderError.ORDER_NOT_FOUND));
        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAdminOrders() {
        return orderRepository.findAllByOrderByCreateDateDesc()
                .stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional
    public Order save(Order order) {
        return orderRepository.save(order);
    }

    @Transactional
    public OrderResponse changeStatus(long id, OrderStatus nextStatus) {
        Order order = orderRepository.findWithItemsById(id).orElseThrow(() ->
                new BusinessException(OrderError.ORDER_NOT_FOUND));
        order.changeStatus(nextStatus);

        return OrderResponse.from(order);
    }
}
