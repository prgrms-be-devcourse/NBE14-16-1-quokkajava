package com.cafeproject.global.webMvc;

import com.cafeproject.domain.product.service.ProductImageStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.concurrent.TimeUnit;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    // 기본 상품 이미지 경로 (ImageUrlValidator 가 허용하는 /images/... 와 같은 경로)
    public static final String DEFAULT_IMAGE_URL_PREFIX = "/images/";

    private final ProductImageStorage productImageStorage;

    // 허용할 프론트 주소 (app.cors.allowed-origins, 쉼표로 여러 개)
    @Value("${app.cors.allowed-origins}")
    private String[] allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry
                .addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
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

        // 기본 상품 이미지 내려주기: GET /images/<경로> → 서버 안(src/main/resources/images/)의 파일
        // 기본 상품(BaseInitData)이 /images/products/1~4.png 를 쓴다. 예전에는 프론트 public 폴더에 있었다
        // 같은 이름으로 파일을 바꿀 수 있으므로 업로드 이미지처럼 1년·immutable로 두지 않는다
        registry
                .addResourceHandler(DEFAULT_IMAGE_URL_PREFIX + "**")
                .addResourceLocations("classpath:/images/")
                .setCacheControl(CacheControl.maxAge(1, TimeUnit.DAYS).cachePublic());
    }
}
