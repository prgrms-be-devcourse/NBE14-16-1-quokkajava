package com.cafeproject.domain.order.controller;

import com.cafeproject.domain.order.dto.OrderItemResponse;
import com.cafeproject.domain.order.dto.OrderResponse;
import com.cafeproject.domain.order.entity.Order;
import com.cafeproject.domain.order.entity.OrderStatus;
import com.cafeproject.domain.order.service.OrderService;
import com.cafeproject.domain.product.dto.ProductRequestDTO;
import com.cafeproject.domain.product.entity.Product;
import com.cafeproject.domain.product.service.ProductService;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AdminOrderControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private OrderService orderService;
    @Autowired
    private ProductService productService;

    @BeforeEach
    void setUp() {
        Product product1 = productService.create(new ProductRequestDTO("에티오피아 예가체프", "에티오피아", "꽃향과 산미가 좋은 원두", null, 15000, true));
        Product product2 = productService.create(new ProductRequestDTO("콜롬비아 수프리모", "콜롬비아", "고소하고 균형 잡힌 원두", null, 13000, true));

        LocalDate today = LocalDate.now();

        Order order1 = Order.create("user1@test.com", "서울시 강남구 테헤란로 1", "06234", today);
        order1.addItem(product1, 2);
        order1.addItem(product2, 1);
        orderService.save(order1);

        Order order2 = Order.create("user2@test.com", "서울시 마포구 양화로 2", "04044", today.plusDays(1));
        order2.addItem(product2, 3);
        orderService.save(order2);
    }

//    @Test
//    @DisplayName("관리자 주문 다건조회")
//    void t1() throws Exception {
//        ResultActions resultActions = mockMvc
//                .perform(
//                        get("/api/admin/orders")
//                )
//                .andDo(print());
//
//        List<OrderResponse> orders = orderService.getAdminOrders();
//
//        resultActions
//                .andExpect(handler().handlerType(ApiAdminOrderController.class))
//                .andExpect(handler().methodName("getItems"))
//                .andExpect(status().isOk())
//                .andExpect(jsonPath("$.statusCode").value(200))
//                .andExpect(jsonPath("$.message").value("주문 목록 조회 성공"))
//                .andExpect(jsonPath("$.data.length()").value(orders.size()));
//
//        for (int i = 0; i < orders.size(); i++) {
//            OrderResponse order = orders.get(i);
//            resultActions
//                    .andExpect(jsonPath("$.data[%d].orderId".formatted(i)).value(order.orderId()))
//                    .andExpect(jsonPath("$.data[%d].email".formatted(i)).value(order.email()))
//                    .andExpect(jsonPath("$.data[%d].address".formatted(i)).value(order.address()))
//                    .andExpect(jsonPath("$.data[%d].zipcode".formatted(i)).value(order.zipcode()))
//                    .andExpect(jsonPath("$.data[%d].status".formatted(i)).value(order.status().name()))
//                    .andExpect(jsonPath("$.data[%d].deliveryDate".formatted(i)).value(order.deliveryDate().toString()))
//                    .andExpect(jsonPath("$.data[%d].totalPrice".formatted(i)).value(order.totalPrice()))
//                    .andExpect(jsonPath("$.data[%d].items.length()".formatted(i)).value(order.items().size()))
//                    .andExpect(jsonPath("$.data[%d].createdAt".formatted(i)).value(Matchers.startsWith(order.createdAt().toString().substring(0, 20))))
//                    .andExpect(jsonPath("$.data[%d].updatedAt".formatted(i)).value(Matchers.startsWith(order.updatedAt().toString().substring(0, 20))));
//        }
//    }

    @Test
    @DisplayName("관리자 주문 다건조회(페이지 응답)")
    void t1() throws Exception {
        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                )
                .andDo(print());

        List<OrderResponse> orders = orderService.getAdminOrders(null, null, 0, 20, null, null).content();

        resultActions
                .andExpect(handler().handlerType(ApiAdminOrderController.class))
                .andExpect(handler().methodName("getItems"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("주문 목록 조회 성공"))
                .andExpect(jsonPath("$.data.content.length()").value(orders.size()))
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.totalElements").value(orders.size()))
                .andExpect(jsonPath("$.data.totalPages").value(1));

        for (int i = 0; i < orders.size(); i++) {
            OrderResponse order = orders.get(i);
            resultActions
                    .andExpect(jsonPath("$.data.content[%d].orderId".formatted(i)).value(order.orderId()))
                    .andExpect(jsonPath("$.data.content[%d].email".formatted(i)).value(order.email()))
                    .andExpect(jsonPath("$.data.content[%d].address".formatted(i)).value(order.address()))
                    .andExpect(jsonPath("$.data.content[%d].zipcode".formatted(i)).value(order.zipcode()))
                    .andExpect(jsonPath("$.data.content[%d].status".formatted(i)).value(order.status().name()))
                    .andExpect(jsonPath("$.data.content[%d].deliveryDate".formatted(i)).value(order.deliveryDate().toString()))
                    .andExpect(jsonPath("$.data.content[%d].totalPrice".formatted(i)).value(order.totalPrice()))
                    .andExpect(jsonPath("$.data.content[%d].items.length()".formatted(i)).value(order.items().size()))
                    .andExpect(jsonPath("$.data.content[%d].createdAt".formatted(i)).value(Matchers.startsWith(order.createdAt().toString().substring(0, 20))))
                    .andExpect(jsonPath("$.data.content[%d].updatedAt".formatted(i)).value(Matchers.startsWith(order.updatedAt().toString().substring(0, 20))));
        }
    }

    @Test
    @DisplayName("관리자 주문 단건조회")
    void t2() throws Exception {
        OrderResponse order = orderService.getAdminOrders(null, null, 0, 20, null, null).content().getFirst();
        long id = order.orderId();

        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders/" + id)
                )
                .andDo(print());

        resultActions
                .andExpect(handler().handlerType(ApiAdminOrderController.class))
                .andExpect(handler().methodName("getItem"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("주문 상세 조회 성공"))
                .andExpect(jsonPath("$.data.orderId").value(order.orderId()))
                .andExpect(jsonPath("$.data.email").value(order.email()))
                .andExpect(jsonPath("$.data.address").value(order.address()))
                .andExpect(jsonPath("$.data.zipcode").value(order.zipcode()))
                .andExpect(jsonPath("$.data.status").value(order.status().name()))
                .andExpect(jsonPath("$.data.deliveryDate").value(order.deliveryDate().toString()))
                .andExpect(jsonPath("$.data.totalPrice").value(order.totalPrice()))
                .andExpect(jsonPath("$.data.createdAt").value(Matchers.startsWith(order.createdAt().toString().substring(0, 20))))
                .andExpect(jsonPath("$.data.updatedAt").value(Matchers.startsWith(order.updatedAt().toString().substring(0, 20))))
                .andExpect(jsonPath("$.data.items.length()").value(order.items().size()));

        for (int i = 0; i < order.items().size(); i++) {
            OrderItemResponse item = order.items().get(i);
            resultActions
                    .andExpect(jsonPath("$.data.items[%d].orderItemId".formatted(i)).value(item.orderItemId()))
                    .andExpect(jsonPath("$.data.items[%d].productId".formatted(i)).value(item.productId()))
                    .andExpect(jsonPath("$.data.items[%d].productName".formatted(i)).value(item.productName()))
                    .andExpect(jsonPath("$.data.items[%d].quantity".formatted(i)).value(item.quantity()))
                    .andExpect(jsonPath("$.data.items[%d].unitPrice".formatted(i)).value(item.unitPrice()));
        }
    }

    @Test
    @DisplayName("관리자 주문 단건조회, 404")
    void t3() throws Exception {
        long id = Long.MAX_VALUE;

        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders/" + id)
                )
                .andDo(print());

        resultActions
                .andExpect(handler().handlerType(ApiAdminOrderController.class))
                .andExpect(handler().methodName("getItem"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("101"))
                .andExpect(jsonPath("$.message").value("주문을 찾을 수 없습니다."));
    }

    @Test
    @DisplayName("관리자 주문 상태변경, ORDERED → PREPARING")
    void t4() throws Exception {
        OrderResponse before = orderService.getAdminOrders(null, null, 0, 20, null, null).content().getFirst();
        long id = before.orderId();

        ResultActions resultActions = mockMvc
                .perform(
                        patch("/api/admin/orders/" + id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "status": "PREPARING"
                                        }
                                        """)
                )
                .andDo(print());

        OrderResponse order = orderService.getOrder(id);

        assertThat(order.status()).isEqualTo(OrderStatus.PREPARING);

        resultActions
                .andExpect(handler().handlerType(ApiAdminOrderController.class))
                .andExpect(handler().methodName("modifyStatus"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("주문 상태 변경 성공"))
                .andExpect(jsonPath("$.data.orderId").value(id))
                .andExpect(jsonPath("$.data.status").value("PREPARING"))
                .andExpect(jsonPath("$.data.totalPrice").value(before.totalPrice()))
                .andExpect(jsonPath("$.data.items.length()").value(before.items().size()));
    }

    @Test
    @DisplayName("관리자 주문 상태변경, 단계 건너뛸 시(ORDERED → SHIPPING) 409")
    void t5() throws Exception {
        long id = orderService.getAdminOrders(null, null, 0, 20, null, null).content().getFirst().orderId();

        ResultActions resultActions = mockMvc
                .perform(
                        patch("/api/admin/orders/" + id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "status": "SHIPPING"
                                        }
                                        """)
                )
                .andDo(print());

        assertThat(orderService.getOrder(id).status()).isEqualTo(OrderStatus.ORDERED);

        resultActions
                .andExpect(handler().handlerType(ApiAdminOrderController.class))
                .andExpect(handler().methodName("modifyStatus"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("102"))
                .andExpect(jsonPath("$.message").value("허용되지 않은 주문 상태 변경입니다."));
    }

    @Test
    @DisplayName("관리자 주문 상태변경, 없는 주문 404")
    void t6() throws Exception {
        long id = Long.MAX_VALUE;

        ResultActions resultActions = mockMvc
                .perform(
                        patch("/api/admin/orders/" + id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "status": "PREPARING"
                                        }
                                        """)
                )
                .andDo(print());

        resultActions
                .andExpect(handler().handlerType(ApiAdminOrderController.class))
                .andExpect(handler().methodName("modifyStatus"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("101"))
                .andExpect(jsonPath("$.message").value("주문을 찾을 수 없습니다."));
    }

    @Test
    @DisplayName("관리자 주문 상태변경, 상태 누락 400")
    void t7() throws Exception {
        long id = orderService.getAdminOrders(null, null, 0, 20, null, null).content().getFirst().orderId();

        ResultActions resultActions = mockMvc
                .perform(
                        patch("/api/admin/orders/" + id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {}
                                        """)
                )
                .andDo(print());

        resultActions
                .andExpect(handler().handlerType(ApiAdminOrderController.class))
                .andExpect(handler().methodName("modifyStatus"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("3"));
    }

    @Test
    @DisplayName("관리자 주문 상태변경, 없는 값 400")
    void t8() throws Exception {
        long id = orderService.getAdminOrders(null, null, 0, 20, null, null).content().getFirst().orderId();

        ResultActions resultActions = mockMvc
                .perform(
                        patch("/api/admin/orders/" + id)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "status": "ABC"
                                        }
                                        """)
                )
                .andDo(print());

        resultActions
                .andExpect(handler().handlerType(ApiAdminOrderController.class))
                .andExpect(handler().methodName("modifyStatus"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("3"));
    }

    @Test
    @DisplayName("관리자 주문 페이지, 정상")
    void t9() throws Exception {
        String today = LocalDate.now().toString();

        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("status", "ORDERED")
                                .param("deliveryDate", today)
                                .param("page", "0")
                                .param("size", "100")
                )
                .andDo(print());

        resultActions
                .andExpect(handler().handlerType(ApiAdminOrderController.class))
                .andExpect(handler().methodName("getItems"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("관리자 주문 페이지, 400, 잘못된 status")
    void t10() throws Exception {
        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("status", "ABC")
                )
                .andDo(print());

        resultActions
                .andExpect(handler().handlerType(ApiAdminOrderController.class))
                .andExpect(handler().methodName("getItems"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("5"));
    }

    @Test
    @DisplayName("관리자 주문 페이지, 400, 없는 날짜")
    void t11() throws Exception {
        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("deliveryDate", "2026-13-01")
                )
                .andDo(print());

        resultActions
                .andExpect(handler().handlerType(ApiAdminOrderController.class))
                .andExpect(handler().methodName("getItems"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("5"));
    }

    @Test
    @DisplayName("관리자 주문 페이지, 400, 음수 page")
    void t12() throws Exception {
        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("page", "-1")
                )
                .andDo(print());

        resultActions
                .andExpect(handler().handlerType(ApiAdminOrderController.class))
                .andExpect(handler().methodName("getItems"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("3"))
                .andExpect(jsonPath("$.data[0].field").value("page"));
    }

    @Test
    @DisplayName("관리자 주문 다건조회, status 필터")
    void t16() throws Exception {
        OrderResponse latest = orderService.getAdminOrders(null, null, 0, 20, null, null).content().getFirst();
        orderService.changeStatus(latest.orderId(), OrderStatus.PREPARING);

        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("status", "PREPARING")
                )
                .andDo(print());

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].orderId").value(latest.orderId()))
                .andExpect(jsonPath("$.data.content[0].status").value("PREPARING"));
    }

    @Test
    @DisplayName("관리자 주문 다건조회, deliveryDate 필터")
    void t17() throws Exception {
        LocalDate today = LocalDate.now();

        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("deliveryDate", today.toString())
                )
                .andDo(print());

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].email").value("user1@test.com"))
                .andExpect(jsonPath("$.data.content[0].deliveryDate").value(today.toString()));
    }

    @Test
    @DisplayName("관리자 주문 다건조회, status와 deliveryDate를 함께 걸면 둘 다 만족하는 주문만")
    void t18() throws Exception {
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("status", "ORDERED")
                                .param("deliveryDate", tomorrow.toString())
                )
                .andDo(print());

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].email").value("user2@test.com"))
                .andExpect(jsonPath("$.data.content[0].status").value("ORDERED"));
    }

    @Test
    @DisplayName("관리자 주문 다건조회, 조건에 맞는 주문이 없으면 빈 페이지")
    void t19() throws Exception {
        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("status", "DELIVERED")
                )
                .andDo(print());

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(0))
                .andExpect(jsonPath("$.data.totalElements").value(0))
                .andExpect(jsonPath("$.data.totalPages").value(0));
    }

    @Test
    @DisplayName("관리자 주문 다건조회, size=1이면 첫 페이지에 최신 주문 1건")
    void t20() throws Exception {
        List<OrderResponse> all = orderService.getAdminOrders(null, null, 0, 20, null, null).content();

        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("page", "0")
                                .param("size", "1")
                )
                .andDo(print());

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].orderId").value(all.get(0).orderId()))
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(1))
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(2));
    }

    @Test
    @DisplayName("관리자 주문 다건조회, 두 번째 페이지에는 그다음 주문")
    void t21() throws Exception {
        List<OrderResponse> all = orderService.getAdminOrders(null, null, 0, 20, null, null).content();

        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("page", "1")
                                .param("size", "1")
                )
                .andDo(print());

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].orderId").value(all.get(1).orderId()))
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.totalElements").value(2));
    }

    @Test
    @DisplayName("관리자 주문 다건조회, 범위 밖 페이지는 content만 비고 전체 건수는 유지")
    void t22() throws Exception {
        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("page", "5")
                                .param("size", "1")
                )
                .andDo(print());

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(0))
                .andExpect(jsonPath("$.data.page").value(5))
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(2));
    }

    @Test
    @DisplayName("관리자 주문 검색, 이메일 부분 일치, 대소문자 무시")
    void t23() throws Exception {
        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("searchType", "EMAIL")
                                .param("keyword", " USER1@ ")
                )
                .andDo(print());

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].email").value("user1@test.com"));
    }

    @Test
    @DisplayName("관리자 주문 검색, 상품명 부분 일치")
    void t24() throws Exception {
        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("searchType", "PRODUCT_NAME")
                                .param("keyword", "예가체프")
                )
                .andDo(print());

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].email").value("user1@test.com"))
                .andExpect(jsonPath("$.data.content[0].items.length()").value(2));
    }

    @Test
    @DisplayName("관리자 주문 검색, 상품 여러 개가 걸린 주문도 한 번만 나오는지 확인")
    void t25() throws Exception {
        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("searchType", "PRODUCT_NAME")
                                .param("keyword", "프")
                )
                .andDo(print());

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.content.length()").value(2))
                .andExpect(jsonPath("$.data.content[*].email",
                        Matchers.containsInAnyOrder("user1@test.com", "user2@test.com")));
    }

    @Test
    @DisplayName("관리자 주문 검색, 우편번호 부분 일치")
    void t26() throws Exception {
        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("searchType", "ZIPCODE")
                                .param("keyword", "0404")
                )
                .andDo(print());

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].zipcode").value("04044"));
    }

    @Test
    @DisplayName("관리자 주문 검색, 일치하는 주문이 없으면 빈 페이지")
    void t27() throws Exception {
        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("searchType", "EMAIL")
                                .param("keyword", "nobody")
                )
                .andDo(print());

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(0))
                .andExpect(jsonPath("$.data.totalElements").value(0));
    }

    @Test
    @DisplayName("관리자 주문 검색, 이스케이프 문자")
    void t28() throws Exception {
        mockMvc.perform(get("/api/admin/orders").param("searchType", "EMAIL").param("keyword", "user_"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));

        mockMvc.perform(get("/api/admin/orders").param("searchType", "EMAIL").param("keyword", "%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(0));
    }

    @Test
    @DisplayName("관리자 주문 검색, 배송일 필터와 함께 걸기")
    void t29() throws Exception {
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("searchType", "PRODUCT_NAME")
                                .param("keyword", "수프리모")
                                .param("deliveryDate", tomorrow.toString())
                )
                .andDo(print());

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].email").value("user2@test.com"));
    }

    @Test
    @DisplayName("관리자 주문 검색, 상태 필터와 함께 걸기")
    void t30() throws Exception {
        OrderResponse latest = orderService.getAdminOrders(null, null, 0, 20, null, null).content().getFirst();
        orderService.changeStatus(latest.orderId(), OrderStatus.PREPARING);

        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("searchType", "EMAIL")
                                .param("keyword", "test.com")
                                .param("status", "PREPARING")
                )
                .andDo(print());

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].orderId").value(latest.orderId()));
    }

    @Test
    @DisplayName("관리자 주문 검색, 페이지를 나눠도 검색 결과 기준 유지")
    void t31() throws Exception {
        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("searchType", "PRODUCT_NAME")
                                .param("keyword", "프")
                                .param("page", "0")
                                .param("size", "1")
                )
                .andDo(print());

        resultActions
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(2));
    }

    @Test
    @DisplayName("관리자 주문 검색, 400, keyword만 있고 searchType이 없음")
    void t32() throws Exception {
        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("keyword", "user1")
                )
                .andDo(print());

        resultActions
                .andExpect(handler().methodName("getItems"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("6"));
    }

    @Test
    @DisplayName("관리자 주문 검색, 400, 존재하지 않는 searchType")
    void t33() throws Exception {
        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                                .param("searchType", "ADDRESS")
                                .param("keyword", "서울")
                )
                .andDo(print());

        resultActions
                .andExpect(handler().methodName("getItems"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("5"));
    }
}
