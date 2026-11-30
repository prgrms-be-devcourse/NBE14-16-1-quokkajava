package com.cafeproject.global.webMvc;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 관리자 토큰을 설정했을 때 /api/admin/** 보호가 동작하는지 확인
@SpringBootTest(properties = "app.admin.token=test-admin-token")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AdminTokenInterceptorTest {
    @Autowired
    private MockMvc mvc;

    @Test
    @DisplayName("토큰 없이 관리자 API를 호출하면 401, code 8")
    void noToken() throws Exception {
        mvc.perform(get("/api/admin/products"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("8"));
    }

    @Test
    @DisplayName("틀린 토큰이면 401, code 8")
    void wrongToken() throws Exception {
        mvc.perform(get("/api/admin/products").header(AdminTokenInterceptor.HEADER, "wrong"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("8"));
    }

    @Test
    @DisplayName("맞는 토큰이면 관리자 API 200")
    void correctToken() throws Exception {
        mvc.perform(get("/api/admin/products").header(AdminTokenInterceptor.HEADER, "test-admin-token"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("고객 API는 토큰 없이도 200")
    void customerApiOpen() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("CORS 사전 요청(OPTIONS)은 토큰 없이 통과")
    void preflightPasses() throws Exception {
        mvc.perform(options("/api/admin/products")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk());
    }
}
