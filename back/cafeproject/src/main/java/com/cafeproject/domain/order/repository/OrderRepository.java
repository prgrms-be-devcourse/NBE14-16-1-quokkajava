package com.cafeproject.domain.order.repository;

import com.cafeproject.domain.order.entity.Order;
import com.cafeproject.domain.order.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // 주문 합치기용 (#31): 이메일 + 배송일 + 우편번호 + 주소가 모두 같고, 해당 상태인 주문
    // 서비스에서는 status = ORDERED로 호출 → 이미 준비·배송 중이거나 취소된 주문에는 합치지 않음 (#76 팀 결정에 따라 조정)
    @Query("""
            SELECT o FROM Order o
            WHERE o.email = :email
              AND o.deliveryDate = :deliveryDate
              AND o.zipcode = :zipcode
              AND o.address = :address
              AND o.status = :status
            """)
    Optional<Order> findMergeableOrder(
            String email, LocalDate deliveryDate, String zipcode, String address, OrderStatus status);

    // 내 주문 조회용 (#127): 이메일로 찾고 배송일 최신순
    @EntityGraph(attributePaths = {"items", "items.product"})
    List<Order> findAllByEmailOrderByDeliveryDateDesc(String email);

    // 주문 상세 조회용 (#128): 주문 하나 + 상품 목록까지 한 번에
    @EntityGraph(attributePaths = {"items", "items.product"})
    Optional<Order> findWithItemsById(Long id);

//    @EntityGraph(attributePaths = {"items", "items.product"})
//    List<Order> findAllByOrderByCreateDateDesc();

    // 관리자 주문 페이징(#106)
    @Query(value = """
    SELECT o.id FROM Order o
    WHERE (:status IS NULL OR o.status = :status)
      AND (:deliveryDate IS NULL OR o.deliveryDate = :deliveryDate)
      AND (:email IS NULL OR LOWER(o.email) LIKE :email ESCAPE '\\')
      AND (:zipcode IS NULL OR o.zipcode LIKE :zipcode ESCAPE '\\')
      AND (:productName IS NULL OR EXISTS (
        SELECT oi.id FROM OrderItem oi
        WHERE oi.order = o
          AND LOWER(oi.product.name) LIKE :productName ESCAPE '\\'))
    ORDER BY o.createDate DESC, o.id DESC
    """,
            countQuery = """
    SELECT COUNT(o) FROM Order o
    WHERE (:status IS NULL OR o.status = :status)
      AND (:deliveryDate IS NULL OR o.deliveryDate = :deliveryDate)
      AND (:email IS NULL OR LOWER(o.email) LIKE :email ESCAPE '\\')
      AND (:zipcode IS NULL OR o.zipcode LIKE :zipcode ESCAPE '\\')
      AND (:productName IS NULL OR EXISTS (
        SELECT oi.id FROM OrderItem oi
        WHERE oi.order = o
          AND LOWER(oi.product.name) LIKE :productName ESCAPE '\\'))
    """)
    Page<Long> findAdminOrderIds(
            OrderStatus status, LocalDate deliveryDate, Pageable pageable, String email, String productName, String zipcode);

    @EntityGraph(attributePaths = {"items", "items.product"})
    @Query("SELECT o FROM Order o WHERE o.id IN :ids ORDER BY o.createDate DESC, o.id DESC")
    List<Order> findWithItemsByIdIn(List<Long> ids);
}
