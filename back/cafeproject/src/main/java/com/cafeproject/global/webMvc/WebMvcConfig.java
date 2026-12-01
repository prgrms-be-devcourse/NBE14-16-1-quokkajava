package com.cafeproject.global.webMvc;

import com.cafeproject.domain.product.service.ProductImageStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.concurrent.TimeUnit;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final ProductImageStorage productImageStorage;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry
                .addMapping("/api/**")
//                .allowedOrigins("https://cdpn.io", "http://localhost:3000")
                .allowedOrigins("http://localhost:3000")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH")
                .allowedHeaders("*")
                .allowCredentials(true);
    }

    // 업로드한 상품 이미지 내려주기 (#188): GET /uploads/products/<이름> → app.image.upload-dir 폴더의 파일
    // 이름이 무작위라 같은 이름의 내용이 바뀌지 않으므로 오래 캐시해도 된다
    // 폴더 밖(../ 등)은 스프링이 막는다
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry
                .addResourceHandler(ProductImageStorage.URL_PREFIX + "**")
                .addResourceLocations(productImageStorage.uploadDir().toUri().toString())
                .setCacheControl(CacheControl.maxAge(365, TimeUnit.DAYS).cachePublic().immutable());
    }
}
