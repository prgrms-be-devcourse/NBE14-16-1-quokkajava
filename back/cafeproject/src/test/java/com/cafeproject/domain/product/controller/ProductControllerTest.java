package com.cafeproject.domain.product.controller;

import com.cafeproject.domain.product.dto.ProductRequestDTO;
import com.cafeproject.domain.product.entity.Product;
import com.cafeproject.domain.product.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProductControllerTest {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService.deleteAllInBatch();

        for (int i = 0; i < 4; i++) {
            ProductRequestDTO testData = new ProductRequestDTO(
                    "name" + i,
                    "콜롬비아산~" +  i,
                    "테스트용 데이터입니다" + i,
                    null,
                    100000,
                    i % 2 == 0
            );
            productService.create(testData);
        }
    }

    @Test
    @DisplayName("고객의 상품 다건 조회와 단건 조회")
    void t1() throws Exception {
        // 다건 조회: onSale=true 인 상품(i=0, 2)만, 최신 등록순으로 반환
        mvc.perform(get("/api/products"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].name").value("name2"))
                .andExpect(jsonPath("$.content[1].name").value("name0"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(12))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.hasNext").value(false));

        // 단건 조회: 판매 중인 상품
        Product onSaleProduct = productService.findByName("name0").getFirst();

        mvc.perform(get("/api/products/" + onSaleProduct.getId()))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(onSaleProduct.getId()))
                .andExpect(jsonPath("$.name").value("name0"))
                .andExpect(jsonPath("$.origin").value("콜롬비아산~0"))
                .andExpect(jsonPath("$.description").value("테스트용 데이터입니다0"))
                .andExpect(jsonPath("$.price").value(100000));

        // 단건 조회: 판매 중이 아닌 상품은 404
        Product notOnSaleProduct = productService.findByName("name1").getFirst();

        mvc.perform(get("/api/products/" + notOnSaleProduct.getId()))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("고객 상품 목록 페이징: page·size에 맞춰 나눠 주고, 범위를 벗어난 값은 보정한다")
    void t2() throws Exception {
        // 판매 중 상품 2개를 1개씩 나누면 2페이지
        mvc.perform(get("/api/products").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name").value("name2"))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.hasNext").value(true));

        mvc.perform(get("/api/products").param("page", "1").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("name0"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.hasNext").value(false));

        // 마지막 페이지를 넘으면 빈 목록
        mvc.perform(get("/api/products").param("page", "5").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0))
                .andExpect(jsonPath("$.totalElements").value(2));

        // 음수 page는 0, 너무 큰 size는 최대값(100)으로 맞춘다
        mvc.perform(get("/api/products").param("page", "-1").param("size", "1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(100))
                .andExpect(jsonPath("$.content.length()").value(2));
    }
}