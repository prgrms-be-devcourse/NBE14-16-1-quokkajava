package com.cafeproject.domain.order.controller;

import com.cafeproject.domain.order.entity.Order;
import com.cafeproject.domain.order.entity.OrderItem;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

    @Test
    @DisplayName("관리자 주문 다건조회")
    void t1() throws Exception {
        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders")
                )
                .andDo(print());

        List<Order> orders = orderService.findAll();

        resultActions
                .andExpect(handler().handlerType(ApiAdminOrderController.class))
                .andExpect(handler().methodName("getItems"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(orders.size()));

        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);
            resultActions
                    .andExpect(jsonPath("$[%d].orderId".formatted(i)).value(order.getId()))
                    .andExpect(jsonPath("$[%d].email".formatted(i)).value(order.getEmail()))
                    .andExpect(jsonPath("$[%d].address".formatted(i)).value(order.getAddress()))
                    .andExpect(jsonPath("$[%d].zipcode".formatted(i)).value(order.getZipcode()))
                    .andExpect(jsonPath("$[%d].status".formatted(i)).value(order.getStatus().name()))
                    .andExpect(jsonPath("$[%d].deliveryDate".formatted(i)).value(order.getDeliveryDate().toString()))
                    .andExpect(jsonPath("$[%d].totalPrice".formatted(i)).value(order.getTotalPrice()))
                    .andExpect(jsonPath("$[%d].items.length()".formatted(i)).value(order.getItems().size()))
                    .andExpect(jsonPath("$[%d].createdAt".formatted(i)).value(Matchers.startsWith(order.getCreateDate().toString().substring(0, 20))))
                    .andExpect(jsonPath("$[%d].updatedAt".formatted(i)).value(Matchers.startsWith(order.getModifyDate().toString().substring(0, 20))));
        }
    }

    @Test
    @DisplayName("관리자 주문 단건조회")
    void t2() throws Exception {
        long id = orderService.findAll().getFirst().getId();

        ResultActions resultActions = mockMvc
                .perform(
                        get("/api/admin/orders/" + id)
                )
                .andDo(print());

        Order order = orderService.findById(id).get();

        resultActions
                .andExpect(handler().handlerType(ApiAdminOrderController.class))
                .andExpect(handler().methodName("getItem"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(order.getId()))
                .andExpect(jsonPath("$.email").value(order.getEmail()))
                .andExpect(jsonPath("$.address").value(order.getAddress()))
                .andExpect(jsonPath("$.zipcode").value(order.getZipcode()))
                .andExpect(jsonPath("$.status").value(order.getStatus().name()))
                .andExpect(jsonPath("$.deliveryDate").value(order.getDeliveryDate().toString()))
                .andExpect(jsonPath("$.totalPrice").value(order.getTotalPrice()))
                .andExpect(jsonPath("$.createdAt").value(Matchers.startsWith(order.getCreateDate().toString().substring(0, 20))))
                .andExpect(jsonPath("$.updatedAt").value(Matchers.startsWith(order.getModifyDate().toString().substring(0, 20))))
                .andExpect(jsonPath("$.items.length()").value(order.getItems().size()));

        for (int i = 0; i < order.getItems().size(); i++) {
            OrderItem item = order.getItems().get(i);
            resultActions
                    .andExpect(jsonPath("$.items[%d].orderItemId".formatted(i)).value(item.getId()))
                    .andExpect(jsonPath("$.items[%d].productId".formatted(i)).value(item.getProduct().getId()))
                    .andExpect(jsonPath("$.items[%d].productName".formatted(i)).value(item.getProduct().getName()))
                    .andExpect(jsonPath("$.items[%d].quantity".formatted(i)).value(item.getQuantity()))
                    .andExpect(jsonPath("$.items[%d].unitPrice".formatted(i)).value(item.getUnitPrice()));
        }
    }
}
