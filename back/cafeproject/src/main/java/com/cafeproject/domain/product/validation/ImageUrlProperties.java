package com.cafeproject.domain.product.validation;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * 상품 이미지 설정 (application.yaml 의 app.image)
 *
 * allowedUrlPrefixes: 외부 이미지 주소 허용 목록(화이트리스트). 이 목록이 유일한 기준이다.
 * - 프론트는 목록을 따로 갖지 않는다. 백엔드가 통과시켜 저장한 주소를 그대로 화면에 그린다.
 * - 각 항목은 https:// 로 시작하고 / 로 끝나야 한다 (예: https://res.cloudinary.com/<계정>/)
 *   → 도메인 전체가 아니라 우리 계정·버킷 경로까지 좁힌다. 잘못 적으면 서버가 켜지지 않는다.
 *
 * uploadDir: 업로드한 상품 이미지를 저장하는 폴더 (이미지 서버가 생기기 전까지 백엔드가 직접 저장)
 * - 상대 경로면 서버를 실행한 폴더 기준 (bootRun 이면 back/cafeproject/)
 */
@ConfigurationProperties(prefix = "app.image")
public record ImageUrlProperties(List<String> allowedUrlPrefixes, String uploadDir) {

    public static final String DEFAULT_UPLOAD_DIR = "uploads/products";

    public ImageUrlProperties {
        allowedUrlPrefixes = allowedUrlPrefixes == null ? List.of() : List.copyOf(allowedUrlPrefixes);
        for (String prefix : allowedUrlPrefixes) {
            if (!prefix.startsWith("https://") || !prefix.endsWith("/") || prefix.indexOf('/', "https://".length()) < 0) {
                throw new IllegalStateException(
                        "app.image.allowed-url-prefixes 항목은 https://도메인/경로/ 형식이어야 합니다: " + prefix);
            }
        }
        if (uploadDir == null || uploadDir.isBlank()) {
            uploadDir = DEFAULT_UPLOAD_DIR;
        }
    }
}
