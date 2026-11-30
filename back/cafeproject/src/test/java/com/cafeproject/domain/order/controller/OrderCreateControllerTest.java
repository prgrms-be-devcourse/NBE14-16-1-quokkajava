package com.cafeproject.domain.order.controller;

import com.cafeproject.domain.order.entity.Order;
import com.cafeproject.domain.order.repository.OrderRepository;
import com.cafeproject.domain.product.entity.Product;
import com.cafeproject.domain.product.repository.ProductRepository;
import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// #142 주문 생성 API (POST /api/orders)
// @Transactional: 테스트마다 DB 변경을 롤백해서 테스트끼리 영향을 주지 않는다
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class OrderCreateControllerTest {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final String EMAIL = "order@example.com";
    private static final String ADDRESS = "서울시 강남구 테헤란로 1";
    private static final String ZIPCODE = "06236";

    // 시계를 2026-11-30 13:00(한국)으로 고정 → 배송일이 항상 2026-11-30 (14시 전)
    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(ZonedDateTime.of(2026, 11, 30, 13, 0, 0, 0, SEOUL).toInstant(), SEOUL);
        }
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private EntityManager em;

    private Product beanA;   // 판매 중, 5000원
    private Product beanB;   // 판매 중, 5500원
    private Product offSale; // 판매 중지, 6000원

    @BeforeEach
    void setUp() {
        beanA = productRepository.save(Product.create("주문테스트 원두 A", null, null, null, 5000, true));
        beanB = productRepository.save(Product.create("주문테스트 원두 B", null, null, null, 5500, true));
        offSale = productRepository.save(Product.create("주문테스트 원두 C", null, null, null, 6000, false));
    }

    // ===== 성공: 새 주문 / 합치기 =====

    @Test
    @DisplayName("처음 주문하면 새 주문을 만들고 201, merged: false, 14시 전이라 당일 배송")
    void createOrder_new() throws Exception {
        order(ADDRESS, ZIPCODE, item(beanA, 2), item(beanB, 1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.merged").value(false))
                .andExpect(jsonPath("$.data.status").value("ORDERED"))
                .andExpect(jsonPath("$.data.deliveryDate").value("2026-11-30"))
                .andExpect(jsonPath("$.data.totalPrice").value(5000 * 2 + 5500))
                .andExpect(jsonPath("$.data.items.length()").value(2))
                .andExpect(jsonPath("$.data.items[0].unitPrice").value(5000));
    }

    @Test
    @DisplayName("같은 이메일·주소로 다시 주문하면 기존 주문에 합치고 200, merged: true, 같은 상품은 수량 증가")
    void createOrder_merge() throws Exception {
        long orderId = orderIdOf(order(ADDRESS, ZIPCODE, item(beanA, 2)));

        order(ADDRESS, ZIPCODE, item(beanA, 1), item(beanB, 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.merged").value(true))
                .andExpect(jsonPath("$.data.orderId").value(orderId))
                .andExpect(jsonPath("$.data.items.length()").value(2))
                .andExpect(jsonPath("$.data.items[0].quantity").value(3))
                .andExpect(jsonPath("$.data.items[1].orderItemId").isNumber()) // 합치며 새로 담긴 상품도 id가 채워짐
                .andExpect(jsonPath("$.data.totalPrice").value(5000 * 3 + 5500));
    }

    @Test
    @DisplayName("주소가 다르면 합치지 않고 새 주문 201 (#31: 이메일+배송일+우편번호+주소 기준)")
    void createOrder_differentAddress() throws Exception {
        long firstId = orderIdOf(order(ADDRESS, ZIPCODE, item(beanA, 1)));

        long secondId = orderIdOf(order("서울시 마포구 월드컵로 1", "03900", item(beanA, 1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.merged").value(false)));

        assertThat(secondId).isNotEqualTo(firstId);
    }

    @Test
    @DisplayName("기존 주문이 이미 준비 중(PREPARING)이면 합치지 않고 새 주문 201")
    void createOrder_notMergedWhenPreparing() throws Exception {
        long firstId = orderIdOf(order(ADDRESS, ZIPCODE, item(beanA, 1)));
        // 상태 변경 API(#138)가 아직 없어서 DB를 직접 바꾼다
        em.createNativeQuery("UPDATE orders SET status = 'PREPARING' WHERE id = :id")
                .setParameter("id", firstId)
                .executeUpdate();
        em.clear();

        long secondId = orderIdOf(order(ADDRESS, ZIPCODE, item(beanA, 1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.merged").value(false)));

        assertThat(secondId).isNotEqualTo(firstId);
    }

    // ===== 실패: 상품 =====

    @Test
    @DisplayName("없는 상품이면 404, code 201")
    void createOrder_productNotFound() throws Exception {
        long notExistId = offSale.getId() + 1000;

        order(ADDRESS, ZIPCODE, "{ \"productId\": %d, \"quantity\": 1 }".formatted(notExistId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("201"));
    }

    @Test
    @DisplayName("판매 중지 상품이면 400, code 103")
    void createOrder_productNotOnSale() throws Exception {
        order(ADDRESS, ZIPCODE, item(offSale, 1))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("103"));
    }

    @Test
    @DisplayName("판매 중 상품과 판매 중지 상품을 섞어 주문하면 400이고, 기존 주문은 전혀 바뀌지 않는다")
    void createOrder_rollbackWhenAnyProductFails() throws Exception {
        long orderId = orderIdOf(order(ADDRESS, ZIPCODE, item(beanA, 2)));

        order(ADDRESS, ZIPCODE, item(beanA, 5), item(offSale, 1))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("103"));

        em.clear();
        Order saved = orderRepository.findWithItemsById(orderId).orElseThrow();
        assertThat(saved.getItems()).hasSize(1);
        assertThat(saved.getItems().get(0).getQuantity()).isEqualTo(2);
        assertThat(saved.getTotalPrice()).isEqualTo(5000 * 2);
    }

    // ===== 실패: 입력값 검증 =====

    @Test
    @DisplayName("이메일·우편번호·수량 형식이 틀리면 400, code 3, 틀린 필드를 모두 알려 준다")
    void createOrder_invalidInput() throws Exception {
        String body = """
                {
                  "email": "wrong",
                  "address": "%s",
                  "zipcode": "1234",
                  "items": [ %s ]
                }
                """.formatted(ADDRESS, item(beanA, 0));

        send(body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("3"))
                .andExpect(jsonPath("$.data[*].field")
                        .value(containsInAnyOrder("email", "zipcode", "items[0].quantity")));
    }

    @Test
    @DisplayName("상품 없이 주문하면 400, code 3")
    void createOrder_emptyItems() throws Exception {
        order(ADDRESS, ZIPCODE)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("3"))
                .andExpect(jsonPath("$.data[0].field").value("items"));
    }

    // ===== 고객 주문 상세 조회: 본인 확인 =====

    @Test
    @DisplayName("주문한 이메일로 상세 조회하면 200과 주문 내용을 준다")
    void getMyOrder_sameEmail() throws Exception {
        long orderId = orderIdOf(order(ADDRESS, ZIPCODE, item(beanA, 2)));

        mvc.perform(get("/api/orders/" + orderId).param("email", EMAIL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.orderId").value(orderId))
                .andExpect(jsonPath("$.data.email").value(EMAIL));
    }

    @Test
    @DisplayName("이메일 대소문자만 다르면 본인으로 보고 200")
    void getMyOrder_emailCaseInsensitive() throws Exception {
        long orderId = orderIdOf(order(ADDRESS, ZIPCODE, item(beanA, 1)));

        mvc.perform(get("/api/orders/" + orderId).param("email", EMAIL.toUpperCase()))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("다른 사람 이메일로 조회하면 없는 주문과 똑같이 404, code 101")
    void getMyOrder_otherEmail() throws Exception {
        long orderId = orderIdOf(order(ADDRESS, ZIPCODE, item(beanA, 1)));

        mvc.perform(get("/api/orders/" + orderId).param("email", "other@example.com"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("101"));
    }

    @Test
    @DisplayName("이메일 없이 상세 조회하면 400, code 6")
    void getMyOrder_missingEmail() throws Exception {
        long orderId = orderIdOf(order(ADDRESS, ZIPCODE, item(beanA, 1)));

        mvc.perform(get("/api/orders/" + orderId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("6"));
    }

    // ===== 도우미 =====

    private ResultActions order(String address, String zipcode, String... items) throws Exception {
        String body = """
                {
                  "email": "%s",
                  "address": "%s",
                  "zipcode": "%s",
                  "items": [ %s ]
                }
                """.formatted(EMAIL, address, zipcode, String.join(", ", items));
        return send(body);
    }

    private ResultActions send(String body) throws Exception {
        return mvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private String item(Product product, int quantity) {
        return "{ \"productId\": %d, \"quantity\": %d }".formatted(product.getId(), quantity);
    }

    private long orderIdOf(ResultActions result) throws Exception {
        String json = result.andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(json, "$.data.orderId")).longValue();
    }
}
