package com.cafeproject.domain.order.service;

import com.cafeproject.domain.order.dto.AdminOrderSearchType;
import com.cafeproject.domain.order.dto.OrderCreateRequest;
import com.cafeproject.global.globalExceptionHandler.CommonError;
import com.cafeproject.global.rsData.PageDto;
import com.cafeproject.domain.order.dto.OrderResponse;
import com.cafeproject.domain.order.entity.Order;
import com.cafeproject.domain.order.entity.OrderStatus;
import com.cafeproject.domain.order.exception.OrderError;
import com.cafeproject.domain.order.policy.DeliveryPolicy;
import com.cafeproject.domain.order.repository.OrderRepository;
import com.cafeproject.domain.product.entity.Product;
import com.cafeproject.domain.product.exception.ProductError;
import com.cafeproject.domain.product.repository.ProductRepository;
import com.cafeproject.global.globalExceptionHandler.BusinessException;
import com.cafeproject.domain.order.event.OrderCreatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final DeliveryPolicy deliveryPolicy;
    private final ApplicationEventPublisher eventPublisher;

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

//    @Transactional(readOnly = true)
//    public List<OrderResponse> getAdminOrders() {
//        return orderRepository.findAllByOrderByCreateDateDesc()
//                .stream()
//                .map(OrderResponse::from)
//                .toList();
//    }

    @Transactional
    public Order save(Order order) {
        return orderRepository.save(order);
    }

    // 주문 생성 (#142): 같은 이메일·배송일·우편번호·주소의 ORDERED 주문이 있으면 합치고, 없으면 새로 만든다
    // 중간에 하나라도 실패하면 전체 롤백 (반쪽짜리 주문이 남지 않음)
    @Transactional
    public OrderResponse createOrder(OrderCreateRequest request) {
        // ① 배송일: 14시 전이면 당일, 이후면 다음 날
        LocalDate deliveryDate = deliveryPolicy.deliveryDateNow();

        // ② 상품 확인: 주문을 건드리기 전에 전부 검사 (검사 먼저, 변경 나중)
        List<Product> products = request.items().stream()
                .map(item -> findOrderableProduct(item.productId()))
                .toList();

        // ③ 합칠 주문 찾기: 아직 준비 전(ORDERED)인 주문에만 합친다 (#76 결정 전 기본값)
        Optional<Order> mergeable = orderRepository.findMergeableOrder(
                request.email(), deliveryDate, request.zipcode(), request.address(), OrderStatus.ORDERED);
        boolean merged = mergeable.isPresent();

        // ④ 주문 준비: 있으면 기존 주문, 없으면 새 주문
        Order order = mergeable.orElseGet(() ->
                Order.create(request.email(), request.address(), request.zipcode(), deliveryDate));

        // ⑤ 상품 담기: 같은 상품이면 수량 증가, 아니면 새 줄 (총액은 addItem 안에서 다시 계산)
        for (int i = 0; i < products.size(); i++) {
            order.addItem(products.get(i), request.items().get(i).quantity());
        }

        // ⑥ 저장: 합치기 때 새로 담긴 주문 상품의 id·수정 시각을 응답에 채우려고 바로 DB에 반영
        orderRepository.saveAndFlush(order);

        // ⑦ 이벤트 발행: 누가 듣는지는 모른다 (알림은 커밋 후 리스너가 처리, 실패한 주문은 여기까지 오지 않음)
        eventPublisher.publishEvent(new OrderCreatedEvent(
                order.getId(), order.getEmail(), order.getAddress(),
                order.getTotalPrice(), order.getDeliveryDate(), merged));

        // ⑧ 응답: merged로 컨트롤러가 201(새 주문) / 200(합치기)을 고른다
        return OrderResponse.of(order, merged);
    }

    // 주문 가능한 상품: 없으면 404, 판매 중지면 400
    private Product findOrderableProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException(ProductError.NOT_FOUND));
        if (!product.isOnSale()) {
            throw new BusinessException(OrderError.PRODUCT_NOT_ON_SALE);
        }
        return product;
    }
  
    @Transactional
    public OrderResponse changeStatus(long id, OrderStatus status) {
        Order order = orderRepository.findWithItemsById(id).orElseThrow(() ->
                new BusinessException(OrderError.ORDER_NOT_FOUND));
        order.changeStatus(status);

        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public PageDto<OrderResponse> getAdminOrders(OrderStatus status, LocalDate deliveryDate, int page, int size, AdminOrderSearchType searchType, String keyword) {
        String trimmed = keyword == null ? "" : keyword.trim();
        if(!trimmed.isEmpty() && searchType == null) {
            throw new BusinessException(CommonError.MISSING_PARAMETER);
        }

        String pattern = trimmed.isEmpty() ? null
                : "%" + escapeLike(trimmed.toLowerCase(Locale.ROOT)) + "%";

        String email = null, productName = null, zipcode = null;
        if(pattern != null){
            switch (searchType) {
                case EMAIL -> email = pattern;
                case PRODUCT_NAME -> productName = pattern;
                case ZIPCODE -> zipcode = pattern;
            }
        }

        Page<Long> idPage = orderRepository.findAdminOrderIds(status, deliveryDate, PageRequest.of(page, size), email, productName, zipcode);

        List<OrderResponse> list = idPage.isEmpty() ? List.of()
                : orderRepository.findWithItemsByIdIn(idPage.getContent())
                    .stream()
                    .map(OrderResponse::from)
                    .toList();

        return PageDto.from(new PageImpl<>(list, idPage.getPageable(), idPage.getTotalElements()));
    }
    private static String escapeLike(String str) {
        return str
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
