package com.cafeproject.domain.product.controller;


import com.cafeproject.domain.product.dto.ProductRequestDTO;
import com.cafeproject.domain.product.dto.ProductValidationMessage;
import com.cafeproject.domain.product.entity.Product;
import com.cafeproject.domain.product.service.ProductService;
import com.cafeproject.global.globalExceptionHandler.CommonError;
import com.cafeproject.domain.product.exception.ProductError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
// 외부 이미지 허용 목록이 동작하는지 보려고 이 테스트에서만 한 곳을 허용한다 (t23)
@TestPropertySource(properties = "app.image.allowed-url-prefixes=https://res.cloudinary.com/demo/")
class AdminProductControllerTest {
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
                    true
            );
            productService.create(testData);
        }
    }

    @Test
    @DisplayName("상품 생성")
    void t1() throws Exception {
        ResultActions resultActions = mvc.perform(
          post("/api/admin/products")
                  .contentType(MediaType.APPLICATION_JSON)
                  .content("""
                          {
                            "name": "new coffee",
                            "origin": "new origin",
                            "description": "new description",
                            "imageUrl": "/images/products/1.png",
                            "price": 2000000,
                            "onSale": true
                          }
                          """)
        ).andDo(print());

        Product product = productService.findLatest();

        resultActions.andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(product.getId()))
                .andExpect(jsonPath("$.data.name").value("new coffee"))
                .andExpect(jsonPath("$.data.description").value("new description"))
                .andExpect(jsonPath("$.data.price").value(2000000))
                .andExpect(jsonPath("$.data.origin").value("new origin"))
                .andExpect(jsonPath("$.data.onSale").value(true));
    }

    @Test
    @DisplayName("상품 생성, without imageurl, onsale")
    void t2() throws Exception {
        ResultActions resultActions = mvc.perform(
                post("/api/admin/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                          {
                            "name": "new coffee",
                            "origin": "new origin",
                            "description": "new description",
                            "price": 2000000
                          }
                          """)
        ).andDo(print());

        Product product = productService.findLatest();

        resultActions.andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(product.getId()))
                .andExpect(jsonPath("$.data.name").value("new coffee"))
                .andExpect(jsonPath("$.data.description").value("new description"))
                .andExpect(jsonPath("$.data.price").value(2000000))
                .andExpect(jsonPath("$.data.origin").value("new origin"))
                .andExpect(jsonPath("$.data.onSale").value(true));
    }

    @Test
    @DisplayName("상품 생성, without price - 400 에러")
    void t3() throws Exception {
        ResultActions resultActions = mvc.perform(
                post("/api/admin/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                          {
                            "name": "new coffee",
                            "origin": "new origin",
                            "description": "new description"
                          }
                          """)
        ).andDo(print());

        CommonError error = CommonError.INVALID_INPUT_VALUE;

        resultActions.andExpect(status().is(error.getStatus().value()))
                .andExpect(jsonPath("$.statusCode").value(error.getStatus().value()))
                .andExpect(jsonPath("$.code").value(error.getCode()))
                .andExpect(jsonPath("$.message").value(error.getMessage()))
                .andExpect(jsonPath("$.data[0].field").value("price"))
                .andExpect(jsonPath("$.data[0].reason").value(ProductValidationMessage.PRICE_REQUIRED));

        assertEquals(4, productService.count());
    }

    @Test
    @DisplayName("상품 생성, without name - 400 에러")
    void t4() throws Exception {
        ResultActions resultActions = mvc.perform(
                post("/api/admin/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                          {
                            "origin": "new origin",
                            "description": "new description",
                            "price": 2000000
                          }
                          """)
        ).andDo(print());

        CommonError error = CommonError.INVALID_INPUT_VALUE;

        resultActions.andExpect(status().is(error.getStatus().value()))
                .andExpect(jsonPath("$.statusCode").value(error.getStatus().value()))
                .andExpect(jsonPath("$.code").value(error.getCode()))
                .andExpect(jsonPath("$.message").value(error.getMessage()))
                .andExpect(jsonPath("$.data[0].field").value("name"))
                .andExpect(jsonPath("$.data[0].reason").value(ProductValidationMessage.NAME_REQUIRED));

        assertEquals(4, productService.count());
    }

    @Test
    @DisplayName("상품 다건 조회")
    void t5() throws Exception {
        ResultActions resultActions = mvc.perform(
                get("/api/admin/products")
        ).andDo(print());

        // 최신 등록순(id 내림차순)
        List<Product> products = productService.findAll().stream()
                .sorted(Comparator.comparing(Product::getId).reversed())
                .toList();

        resultActions.andExpect(status().isOk())
                .andExpect(handler().handlerType(AdminProductController.class))
                .andExpect(handler().methodName("getAllItems"))
                .andExpect(jsonPath("$.content.length()").value(products.size()))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(products.size()))
                .andExpect(jsonPath("$.hasNext").value(false));

        for (int i = 0; i < products.size(); i++) {
            Product product = products.get(i);
            resultActions
                    .andExpect(jsonPath("$.content[%d].id".formatted(i)).value(product.getId()))
                    .andExpect(jsonPath("$.content[%d].name".formatted(i)).value(product.getName()))
                    .andExpect(jsonPath("$.content[%d].origin".formatted(i)).value(product.getOrigin()))
                    .andExpect(jsonPath("$.content[%d].description".formatted(i)).value(product.getDescription()))
                    .andExpect(jsonPath("$.content[%d].price".formatted(i)).value(product.getPrice()))
                    .andExpect(jsonPath("$.content[%d].onSale".formatted(i)).value(product.isOnSale()));
        }
    }

    @Test
    @DisplayName("상품 다건 조회, onSale=false 필터")
    void t6() throws Exception {
        Product offSaleProduct = productService.findLatest();
        productService.changeOnSale(offSaleProduct.getId(), false);

        ResultActions resultActions = mvc.perform(
                get("/api/admin/products")
                        .param("onSale", "false")
        ).andDo(print());

        resultActions.andExpect(status().isOk())
                .andExpect(handler().handlerType(AdminProductController.class))
                .andExpect(handler().methodName("getAllItems"))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(offSaleProduct.getId()))
                .andExpect(jsonPath("$.content[0].onSale").value(false));
    }

    @Test
    @DisplayName("상품 다건 조회 페이징: 판매 상태 필터와 page·size를 함께 쓴다")
    void t6_1() throws Exception {
        Product offSaleProduct = productService.findLatest();
        productService.changeOnSale(offSaleProduct.getId(), false);
        long total = productService.count();
        long onSaleCount = productService.findByOnSale(true).size();

        // 전체를 1개씩: 첫 페이지는 가장 최근 상품, 다음 페이지가 있다
        mvc.perform(get("/api/admin/products").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(offSaleProduct.getId()))
                .andExpect(jsonPath("$.totalElements").value(total))
                .andExpect(jsonPath("$.totalPages").value(total))
                .andExpect(jsonPath("$.hasNext").value(true));

        // 판매중만 1개씩: 판매중지 상품은 빠지고 개수도 판매중 기준
        mvc.perform(get("/api/admin/products").param("onSale", "true").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].onSale").value(true))
                .andExpect(jsonPath("$.totalElements").value(onSaleCount));

        // 범위를 벗어난 값은 보정 (음수 page → 0, size 0 → 1)
        mvc.perform(get("/api/admin/products").param("page", "-3").param("size", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(1));
    }

    @Test
    @DisplayName("상품 단건 조회")
    void t7() throws Exception {
        Product product = productService.findLatest();

        ResultActions resultActions = mvc.perform(
                get("/api/admin/products/%d".formatted(product.getId()))
        ).andDo(print());

        resultActions.andExpect(status().isOk())
                .andExpect(handler().handlerType(AdminProductController.class))
                .andExpect(handler().methodName("getItem"))
                .andExpect(jsonPath("$.id").value(product.getId()))
                .andExpect(jsonPath("$.name").value(product.getName()))
                .andExpect(jsonPath("$.origin").value(product.getOrigin()))
                .andExpect(jsonPath("$.description").value(product.getDescription()))
                .andExpect(jsonPath("$.price").value(product.getPrice()))
                .andExpect(jsonPath("$.onSale").value(product.isOnSale()));
    }

    @Test
    @DisplayName("상품 단건 조회, 없는 id - 404 에러")
    void t8() throws Exception {
        long notExistId = productService.findLatest().getId() + 1;

        ResultActions resultActions = mvc.perform(
                get("/api/admin/products/%d".formatted(notExistId))
        ).andDo(print());

        ProductError error = ProductError.NOT_FOUND;

        resultActions.andExpect(status().is(error.getStatus().value()))
                .andExpect(jsonPath("$.statusCode").value(error.getStatus().value()))
                .andExpect(jsonPath("$.code").value(error.getCode()))
                .andExpect(jsonPath("$.message").value(error.getMessage()));
    }

    @Test
    @DisplayName("상품 판매 중지 (PATCH onSale=false) - 200")
    void t9() throws Exception {
        Product product = productService.findLatest();

        ResultActions resultActions = mvc.perform(
                patch("/api/admin/products/%d".formatted(product.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"onSale": false}
                                """)
        ).andDo(print());

        resultActions.andExpect(status().isOk())
                .andExpect(handler().handlerType(AdminProductController.class))
                .andExpect(handler().methodName("modify"))
                .andExpect(jsonPath("$.statusCode").value(200))
                .andExpect(jsonPath("$.message").value("%d번 상품이 수정되었습니다.".formatted(product.getId())));

        assertFalse(productService.findById(product.getId()).isOnSale());
    }

    @Test
    @DisplayName("상품 판매 재개 (PATCH onSale=true) - 200")
    void t10() throws Exception {
        Product product = productService.findLatest();
        productService.changeOnSale(product.getId(), false);

        ResultActions resultActions = mvc.perform(
                patch("/api/admin/products/%d".formatted(product.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"onSale": true}
                                """)
        ).andDo(print());

        resultActions.andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200));

        assertTrue(productService.findById(product.getId()).isOnSale());
    }

    @Test
    @DisplayName("상품 판매 상태 변경, 없는 id - 404 에러")
    void t11() throws Exception {
        long notExistId = productService.findLatest().getId() + 1;

        ResultActions resultActions = mvc.perform(
                patch("/api/admin/products/%d".formatted(notExistId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"onSale": false}
                                """)
        ).andDo(print());

        ProductError error = ProductError.NOT_FOUND;

        resultActions.andExpect(status().is(error.getStatus().value()))
                .andExpect(jsonPath("$.statusCode").value(error.getStatus().value()))
                .andExpect(jsonPath("$.code").value(error.getCode()))
                .andExpect(jsonPath("$.message").value(error.getMessage()));
    }

    @Test
    @DisplayName("상품 판매 상태 변경, onSale 누락 - 400 에러")
    void t12() throws Exception {
        Product product = productService.findLatest();

        ResultActions resultActions = mvc.perform(
                patch("/api/admin/products/%d".formatted(product.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")
        ).andDo(print());

        CommonError error = CommonError.INVALID_INPUT_VALUE;

        resultActions.andExpect(status().is(error.getStatus().value()))
                .andExpect(jsonPath("$.statusCode").value(error.getStatus().value()))
                .andExpect(jsonPath("$.code").value(error.getCode()))
                .andExpect(jsonPath("$.message").value(error.getMessage()))
                .andExpect(jsonPath("$.data[0].field").value("onSale"))
                .andExpect(jsonPath("$.data[0].reason").value(ProductValidationMessage.ON_SALE_REQUIRED));

        assertTrue(productService.findById(product.getId()).isOnSale());
    }

    @Test
    @DisplayName("상품 판매 상태 변경, 본문 없음 - 400 에러")
    void t13() throws Exception {
        Product product = productService.findLatest();

        ResultActions resultActions = mvc.perform(
                patch("/api/admin/products/%d".formatted(product.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
        ).andDo(print());

        CommonError error = CommonError.INVALID_INPUT_VALUE;

        resultActions.andExpect(status().is(error.getStatus().value()))
                .andExpect(jsonPath("$.statusCode").value(error.getStatus().value()))
                .andExpect(jsonPath("$.code").value(error.getCode()))
                .andExpect(jsonPath("$.message").value(error.getMessage()));

        assertTrue(productService.findById(product.getId()).isOnSale());
    }

    @Test
    @DisplayName("상품 생성, 잘못된 JSON 형식 - 400 에러")
    void t14() throws Exception {
        ResultActions resultActions = mvc.perform(
                post("/api/admin/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                          {
                            "name": "new coffee",
                            "price":
                          """)
        ).andDo(print());

        CommonError error = CommonError.INVALID_INPUT_VALUE;

        resultActions.andExpect(status().is(error.getStatus().value()))
                .andExpect(jsonPath("$.statusCode").value(error.getStatus().value()))
                .andExpect(jsonPath("$.code").value(error.getCode()))
                .andExpect(jsonPath("$.message").value(error.getMessage()));

        assertEquals(4, productService.count());
    }

    // ===== #157 PUT 수정 규칙: null이면 유지, 0원·빈 문자열 반영, name은 공백 불가 =====

    @Test
    @DisplayName("상품 수정, 가격 0원 - 0원으로 반영")
    void t15() throws Exception {
        Product product = productService.findLatest();

        ResultActions resultActions = mvc.perform(
                put("/api/admin/products/%d".formatted(product.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"price": 0}
                                """)
        ).andDo(print());

        resultActions.andExpect(status().isOk())
                .andExpect(jsonPath("$.data.price").value(0));

        assertEquals(0, productService.findById(product.getId()).getPrice());
    }

    @Test
    @DisplayName("상품 수정, 빈 문자열 - 해당 필드를 비움(null)")
    void t16() throws Exception {
        Product product = productService.findLatest();

        ResultActions resultActions = mvc.perform(
                put("/api/admin/products/%d".formatted(product.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"origin": "", "description": ""}
                                """)
        ).andDo(print());

        resultActions.andExpect(status().isOk());

        Product modified = productService.findById(product.getId());
        assertNull(modified.getOrigin());
        assertNull(modified.getDescription());
    }

    @Test
    @DisplayName("상품 수정, 보내지 않은 필드 - 기존 값 유지")
    void t17() throws Exception {
        Product product = productService.findLatest();
        String originalName = product.getName();
        String originalOrigin = product.getOrigin();
        String originalDescription = product.getDescription();
        int originalPrice = product.getPrice();

        ResultActions resultActions = mvc.perform(
                put("/api/admin/products/%d".formatted(product.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")
        ).andDo(print());

        resultActions.andExpect(status().isOk());

        Product modified = productService.findById(product.getId());
        assertEquals(originalName, modified.getName());
        assertEquals(originalOrigin, modified.getOrigin());
        assertEquals(originalDescription, modified.getDescription());
        assertEquals(originalPrice, modified.getPrice());
        assertTrue(modified.isOnSale());
    }

    @Test
    @DisplayName("상품 수정, name 빈 문자열/공백 - 400 에러")
    void t18() throws Exception {
        Product product = productService.findLatest();
        String originalName = product.getName();

        for (String blankName : List.of("", "   ")) {
            ResultActions resultActions = mvc.perform(
                    put("/api/admin/products/%d".formatted(product.getId()))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"name": "%s"}
                                    """.formatted(blankName))
            ).andDo(print());

            CommonError error = CommonError.INVALID_INPUT_VALUE;

            resultActions.andExpect(status().is(error.getStatus().value()))
                    .andExpect(jsonPath("$.code").value(error.getCode()))
                    .andExpect(jsonPath("$.data[0].field").value("name"))
                    .andExpect(jsonPath("$.data[0].reason").value(ProductValidationMessage.NAME_NOT_BLANK));
        }

        assertEquals(originalName, productService.findById(product.getId()).getName());
    }

    // ===== #162 이미지 URL 검증 (정규식 상수화 후에도 생성·수정 모두 동일하게 동작) =====

    @Test
    @DisplayName("상품 생성/수정, http(s)가 아닌 imageUrl - 400 에러")
    void t19() throws Exception {
        Product product = productService.findLatest();
        CommonError error = CommonError.INVALID_INPUT_VALUE;

        mvc.perform(
                post("/api/admin/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "new coffee", "price": 1000, "imageUrl": "ftp://example.com/a.png"}
                                """)
        ).andDo(print())
                .andExpect(status().is(error.getStatus().value()))
                .andExpect(jsonPath("$.data[0].field").value("imageUrl"))
                .andExpect(jsonPath("$.data[0].reason").value(ProductValidationMessage.IMAGE_URL_INVALID));

        mvc.perform(
                put("/api/admin/products/%d".formatted(product.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"imageUrl": "ftp://example.com/a.png"}
                                """)
        ).andDo(print())
                .andExpect(status().is(error.getStatus().value()))
                .andExpect(jsonPath("$.data[0].field").value("imageUrl"))
                .andExpect(jsonPath("$.data[0].reason").value(ProductValidationMessage.IMAGE_URL_INVALID));

        assertEquals(4, productService.count());
    }

    // ===== 이미지를 프론트 public 폴더·업로드 경로로 둘 수 있게 "/"로 시작하는 경로도 허용 =====

    @Test
    @DisplayName("상품 생성/수정, /로 시작하는 이미지 경로 - 성공")
    void t20() throws Exception {
        Product product = productService.findLatest();

        mvc.perform(
                post("/api/admin/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "new coffee", "price": 1000, "imageUrl": "/images/products/1.png"}
                                """)
        ).andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.imageUrl").value("/images/products/1.png"));

        mvc.perform(
                put("/api/admin/products/%d".formatted(product.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"imageUrl": "/uploads/products/abc.png"}
                                """)
        ).andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.imageUrl").value("/uploads/products/abc.png"));
    }

    @Test
    @DisplayName("상품 생성, 허용 목록에 없는 외부 주소·이미지 폴더가 아닌 경로 - 400 에러")
    void t21() throws Exception {
        CommonError error = CommonError.INVALID_INPUT_VALUE;

        for (String imageUrl : List.of(
                // 외부 이미지 주소 (허용 목록이 비어 있으므로 모두 거절)
                "https://placehold.co/600x400/orange/white", "http://example.com/a.png",
                "//evil.example.com/a.png", "/images/a b.png", "images/a.png",
                // 이미지 폴더(/images/, /uploads/products/)가 아닌 경로
                "/api/admin/products", "/etc/passwd", "/images", "/images/",
                // . 또는 ..으로 시작하는 경로 조각
                "/images/../a.png", "/uploads/products/../../a.png", "/images/.hidden.png")) {
            mvc.perform(
                    post("/api/admin/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"name": "new coffee", "price": 1000, "imageUrl": "%s"}
                                    """.formatted(imageUrl))
            ).andDo(print())
                    .andExpect(status().is(error.getStatus().value()))
                    .andExpect(jsonPath("$.data[0].field").value("imageUrl"))
                    .andExpect(jsonPath("$.data[0].reason").value(ProductValidationMessage.IMAGE_URL_INVALID));
        }

        assertEquals(4, productService.count());
    }

    @Test
    @DisplayName("상품 생성/수정, 255자를 넘는 imageUrl - 400 에러 (DB 에러 500이 아니라)")
    void t22() throws Exception {
        Product product = productService.findLatest();
        CommonError error = CommonError.INVALID_INPUT_VALUE;
        String ok = "/images/" + "a".repeat(255 - "/images/".length());
        String tooLong = ok + "a";

        mvc.perform(
                post("/api/admin/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "new coffee", "price": 1000, "imageUrl": "%s"}
                                """.formatted(ok))
        ).andDo(print())
                .andExpect(status().isCreated());

        mvc.perform(
                post("/api/admin/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "new coffee", "price": 1000, "imageUrl": "%s"}
                                """.formatted(tooLong))
        ).andDo(print())
                .andExpect(status().is(error.getStatus().value()))
                .andExpect(jsonPath("$.data[0].field").value("imageUrl"))
                .andExpect(jsonPath("$.data[0].reason").value(ProductValidationMessage.IMAGE_URL_SIZE));

        mvc.perform(
                put("/api/admin/products/%d".formatted(product.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"imageUrl": "%s"}
                                """.formatted(tooLong))
        ).andDo(print())
                .andExpect(status().is(error.getStatus().value()))
                .andExpect(jsonPath("$.data[0].field").value("imageUrl"))
                .andExpect(jsonPath("$.data[0].reason").value(ProductValidationMessage.IMAGE_URL_SIZE));
    }

    // ===== #188 외부 이미지 허용 목록 (app.image.allowed-url-prefixes, 이 테스트 클래스는 demo 계정만 허용) =====

    @Test
    @DisplayName("상품 생성/수정, 허용 목록에 있는 외부 주소 - 성공")
    void t23() throws Exception {
        Product product = productService.findLatest();
        String allowed = "https://res.cloudinary.com/demo/image/upload/products/a.png";

        mvc.perform(
                post("/api/admin/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "new coffee", "price": 1000, "imageUrl": "%s"}
                                """.formatted(allowed))
        ).andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.imageUrl").value(allowed));

        mvc.perform(
                put("/api/admin/products/%d".formatted(product.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"imageUrl": "%s"}
                                """.formatted(allowed))
        ).andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.imageUrl").value(allowed));
    }

    @Test
    @DisplayName("상품 생성, 허용 목록의 다른 계정·http·경로 조작·공백 - 400 에러")
    void t24() throws Exception {
        CommonError error = CommonError.INVALID_INPUT_VALUE;

        for (String imageUrl : List.of(
                "https://res.cloudinary.com/other/a.png",          // 같은 도메인의 다른 계정
                "https://res.cloudinary.com/demox/a.png",          // 접두어만 비슷한 계정
                "http://res.cloudinary.com/demo/a.png",            // https가 아님
                "https://res.cloudinary.com/demo/../other/a.png",  // 경로 조작으로 다른 계정
                "https://res.cloudinary.com/demo/a b.png",         // 공백
                "https://res.cloudinary.com/demo/")) {             // 접두어만 있고 파일이 없음
            mvc.perform(
                    post("/api/admin/products")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"name": "new coffee", "price": 1000, "imageUrl": "%s"}
                                    """.formatted(imageUrl))
            ).andDo(print())
                    .andExpect(status().is(error.getStatus().value()))
                    .andExpect(jsonPath("$.data[0].field").value("imageUrl"))
                    .andExpect(jsonPath("$.data[0].reason").value(ProductValidationMessage.IMAGE_URL_INVALID));
        }

        assertEquals(4, productService.count());
    }
}
