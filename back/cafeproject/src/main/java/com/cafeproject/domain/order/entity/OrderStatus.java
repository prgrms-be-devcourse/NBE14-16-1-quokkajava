package com.cafeproject.domain.order.entity;

//ERD의 ORDERS TABLE 참조

public enum OrderStatus {
    ORDERED,     // 주문 접수
    PREPARING,   // 상품 준비 중
    SHIPPING,    // 배송 중
    DELIVERED,   // 배송 완료
    CANCELED;     // 취소

    //관리자 주문 상태변경 로직
    public boolean canStatusBeChanged(OrderStatus next){
        return switch(this) {
            case ORDERED -> next == PREPARING || next == CANCELED;
            case PREPARING -> next == SHIPPING || next == CANCELED;
            case SHIPPING -> next == DELIVERED;
            case DELIVERED, CANCELED -> false;
        };
    }
}
