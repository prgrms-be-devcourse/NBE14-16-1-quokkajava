package com.cafeproject.domain.product.controller;

import com.cafeproject.domain.product.dto.ProductRequestDTO;
import com.cafeproject.domain.product.entity.Product;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import com.cafeproject.domain.product.exception.ProductError;
import com.cafeproject.domain.product.service.ProductService;
import com.cafeproject.global.globalExceptionHandler.CommonError;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// 상품 이미지 업로드 (#188): 이미지 서버가 생기기 전까지 백엔드가 자기 폴더에 저장하고 내려준다
@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
class AdminProductImageControllerTest {

    @TempDir
    static Path uploadDir;

    @DynamicPropertySource
    static void uploadDir(DynamicPropertyRegistry registry) {
        registry.add("app.image.upload-dir", () -> uploadDir.toString());
    }

    @Autowired
    private MockMvc mvc;

    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a};

    private static byte[] png(int size) {
        byte[] bytes = Arrays.copyOf(PNG_SIGNATURE, size);
        Arrays.fill(bytes, PNG_SIGNATURE.length, size, (byte) 7);
        return bytes;
    }

    @Autowired
    private ProductService productService;

    // 업로드하고 받은 url ("/uploads/products/<이름>")
    private String upload() throws Exception {
        MvcResult result = mvc.perform(
                multipart("/api/admin/products/images")
                        .file(new MockMultipartFile("file", "photo.png", "image/png", png(100)))
        ).andExpect(status().isCreated()).andReturn();
        return com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.data.url");
    }

    private static String nameOf(String url) {
        return url.substring(url.lastIndexOf('/') + 1);
    }

    // ===== 수정으로 이미지를 바꾸면 이전 업로드 파일을 지운다 =====
    // 파일 삭제는 저장(커밋)이 끝난 뒤에 하므로 이 테스트들은 @Transactional 없이 돌리고, 만든 상품은 직접 지운다

    private Product createProduct(String imageUrl) {
        return productService.create(new ProductRequestDTO("image test", null, null, imageUrl, 1000, true));
    }

    private ResultActions changeImage(long productId, String imageUrl) throws Exception {
        return mvc.perform(
                put("/api/admin/products/%d".formatted(productId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"imageUrl": "%s"}
                                """.formatted(imageUrl))
        ).andDo(print());
    }

    @Test
    @DisplayName("수정으로 업로드 이미지를 바꾸면 이전 파일은 지워지고 새 파일은 남는다")
    void t10() throws Exception {
        String before = upload();
        String after = upload();
        Product product = createProduct(before);
        try {
            changeImage(product.getId(), after).andExpect(status().isOk());

            assertFalse(Files.exists(uploadDir.resolve(nameOf(before))));
            assertTrue(Files.exists(uploadDir.resolve(nameOf(after))));
        } finally {
            productService.deleteById(product.getId());
        }
    }

    @Test
    @DisplayName("다른 상품도 쓰고 있는 이미지는 바꿔도 지우지 않는다")
    void t11() throws Exception {
        String shared = upload();
        Product first = createProduct(shared);
        Product second = createProduct(shared);
        try {
            changeImage(first.getId(), "/images/products/1.png").andExpect(status().isOk());

            assertTrue(Files.exists(uploadDir.resolve(nameOf(shared))));
        } finally {
            productService.deleteById(first.getId());
            productService.deleteById(second.getId());
        }
    }

    @Test
    @DisplayName("수정이 실패하면(400) 이전 파일을 지우지 않는다")
    void t12() throws Exception {
        String before = upload();
        Product product = createProduct(before);
        try {
            changeImage(product.getId(), "https://evil.example.com/a.png").andExpect(status().isBadRequest());

            assertTrue(Files.exists(uploadDir.resolve(nameOf(before))));
        } finally {
            productService.deleteById(product.getId());
        }
    }

    // ===== 업로드했지만 상품 저장이 실패했을 때 프론트가 지우는 API =====

    @Test
    @DisplayName("업로드한 이미지 삭제 - 200, 파일이 지워지고 다시 받을 수 없다")
    void t7() throws Exception {
        String url = upload();

        mvc.perform(delete("/api/admin/products/images/%s".formatted(nameOf(url))))
                .andDo(print())
                .andExpect(status().isOk());

        assertFalse(Files.exists(uploadDir.resolve(nameOf(url))));
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    @DisplayName("상품이 쓰고 있는 이미지 삭제 - 409, 파일은 그대로")
    void t8() throws Exception {
        String url = upload();
        productService.create(new ProductRequestDTO("new coffee", null, null, url, 1000, true));
        ProductError error = ProductError.IMAGE_IN_USE;

        mvc.perform(delete("/api/admin/products/images/%s".formatted(nameOf(url))))
                .andDo(print())
                .andExpect(status().is(error.getStatus().value()))
                .andExpect(jsonPath("$.code").value(error.getCode()));

        assertTrue(Files.exists(uploadDir.resolve(nameOf(url))));
    }

    @Test
    @DisplayName("업로드 이미지 삭제, 없는 파일·서버가 만든 이름 형식이 아님 - 404")
    void t9() throws Exception {
        ProductError error = ProductError.IMAGE_NOT_FOUND;

        for (String name : java.util.List.of(
                "00000000-0000-0000-0000-000000000000.png", // 없는 파일
                "photo.png",                                 // 서버가 만든 이름 형식이 아님
                "..")) {
            mvc.perform(delete("/api/admin/products/images/%s".formatted(name)))
                    .andDo(print())
                    .andExpect(status().is(error.getStatus().value()))
                    .andExpect(jsonPath("$.code").value(error.getCode()));
        }
    }

    @Test
    @DisplayName("이미지 업로드 - 201, 무작위 이름으로 저장하고 그 경로로 다시 받을 수 있다")
    void t1() throws Exception {
        byte[] bytes = png(100);

        MvcResult result = mvc.perform(
                multipart("/api/admin/products/images")
                        .file(new MockMultipartFile("file", "photo.png", "image/png", bytes))
        ).andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.url").value(org.hamcrest.Matchers.matchesPattern(
                        "^/uploads/products/[0-9a-f-]{36}\\.png$")))
                .andReturn();

        String url = com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.data.url");
        Path saved = uploadDir.resolve(url.substring(url.lastIndexOf('/') + 1));
        assertArrayEquals(bytes, Files.readAllBytes(saved));

        mvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(bytes));
    }

    @Test
    @DisplayName("이미지 업로드, 이미지인 척한 파일 - 400 (확장자·Content-Type이 아니라 파일 내용으로 판단)")
    void t2() throws Exception {
        ProductError error = ProductError.IMAGE_TYPE_NOT_ALLOWED;

        mvc.perform(
                multipart("/api/admin/products/images")
                        .file(new MockMultipartFile("file", "x.png", "image/png", "<svg onload=alert(1)>".getBytes()))
        ).andDo(print())
                .andExpect(status().is(error.getStatus().value()))
                .andExpect(jsonPath("$.code").value(error.getCode()))
                .andExpect(jsonPath("$.message").value(error.getMessage()));
    }

    @Test
    @DisplayName("이미지 업로드, 빈 파일 - 400")
    void t3() throws Exception {
        ProductError error = ProductError.IMAGE_REQUIRED;

        mvc.perform(
                multipart("/api/admin/products/images")
                        .file(new MockMultipartFile("file", "empty.png", "image/png", new byte[0]))
        ).andDo(print())
                .andExpect(status().is(error.getStatus().value()))
                .andExpect(jsonPath("$.code").value(error.getCode()));
    }

    @Test
    @DisplayName("이미지 업로드, 5MB 초과 - 400")
    void t4() throws Exception {
        ProductError error = ProductError.IMAGE_TOO_LARGE;

        mvc.perform(
                multipart("/api/admin/products/images")
                        .file(new MockMultipartFile("file", "big.png", "image/png", png(5 * 1024 * 1024 + 1)))
        ).andDo(print())
                .andExpect(status().is(error.getStatus().value()))
                .andExpect(jsonPath("$.code").value(error.getCode()));
    }

    @Test
    @DisplayName("이미지 업로드, file 항목 없음 - 400 (500이 아니라)")
    void t5() throws Exception {
        CommonError error = CommonError.MISSING_PARAMETER;

        mvc.perform(multipart("/api/admin/products/images"))
                .andDo(print())
                .andExpect(status().is(error.getStatus().value()))
                .andExpect(jsonPath("$.code").value(error.getCode()));
    }

    @Test
    @DisplayName("업로드 폴더에 없는 파일 - 404")
    void t6() throws Exception {
        mvc.perform(get("/uploads/products/00000000-0000-0000-0000-000000000000.png"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("기본 상품 이미지 /images/products/1~4.png - 백엔드가 200으로 내려준다, 없는 파일은 404")
    void t13() throws Exception {
        for (int i = 1; i <= 4; i++) {
            mvc.perform(get("/images/products/%d.png".formatted(i)))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType("image/png"));
        }
        mvc.perform(get("/images/products/none.png"))
                .andExpect(status().isNotFound());
    }
}
