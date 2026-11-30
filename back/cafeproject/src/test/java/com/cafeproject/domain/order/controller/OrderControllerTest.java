package com.cafeproject.domain.order.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrderControllerTest {
    @Autowired
    private MockMvc mvc;

    // ===== #127 내 주문 목록 조회 =====

    @Test
    @DisplayName("주문이 없는 이메일로 조회하면 200과 빈 목록을 준다")
    void getMyOrders_noOrders() throws Exception {
        mvc.perform(get("/api/orders").param("email", "none@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("이메일 형식이 틀리면 400, code 3")
    void getMyOrders_invalidEmail() throws Exception {
        mvc.perform(get("/api/orders").param("email", "wrong"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("3"));
    }

    @Test
    @DisplayName("이메일 형식이 틀리면 data에 어떤 파라미터가 왜 틀렸는지 담는다 (#162)")
    void getMyOrders_invalidEmail_fieldDetail() throws Exception {
        mvc.perform(get("/api/orders").param("email", "wrong"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("3"))
                .andExpect(jsonPath("$.data[0].field").value("email"))
                .andExpect(jsonPath("$.data[0].reason").isNotEmpty());
    }

    @Test
    @DisplayName("이메일 파라미터가 없으면 400, code 6")
    void getMyOrders_missingEmail() throws Exception {
        mvc.perform(get("/api/orders"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("6"));
    }

    // ===== #128 주문 상세 조회 =====

    @Test
    @DisplayName("없는 주문 id로 조회하면 404, code 101")
    void getOrder_notFound() throws Exception {
        mvc.perform(get("/api/orders/999").param("email", "a@example.com"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("101"));
    }

    @Test
    @DisplayName("id가 숫자가 아니면 400, code 5")
    void getOrder_invalidId() throws Exception {
        mvc.perform(get("/api/orders/abc").param("email", "a@example.com"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("5"));
    }
}
