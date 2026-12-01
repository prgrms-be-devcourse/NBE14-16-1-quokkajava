package com.cafeproject.domain.product.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 상품 imageUrl 규칙 (이미지 주소의 유일한 기준. 프론트는 이 결과를 믿고 그대로 그린다)
 *
 * 1. 우리 경로: /images/... (백엔드 기본 이미지, src/main/resources/images), /uploads/products/... (관리자 업로드)
 *    경로 조각은 영문·숫자·_·-로 시작해야 한다 → ., .., 숨김 파일, 빈 조각(//)을 막는다
 * 2. 외부 주소: application.yaml 의 app.image.allowed-url-prefixes 에 있는 접두어로 시작하는 https 주소
 *    - 지금 목록은 비어 있다 = 외부 주소는 모두 거절
 *    - 공백, 경로 조작(.., ., %2e, %2f, \)으로 접두어 밖을 가리키는 주소는 거절
 */
public class ImageUrlValidator implements ConstraintValidator<ImageUrl, String> {

    private static final Pattern LOCAL_PATH =
            Pattern.compile("^/(images|uploads/products)(/[A-Za-z0-9_-][A-Za-z0-9._-]*)+$");

    private final ImageUrlProperties properties;

    public ImageUrlValidator(ImageUrlProperties properties) {
        this.properties = properties;
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return LOCAL_PATH.matcher(value).matches() || isAllowedRemote(value);
    }

    private boolean isAllowedRemote(String value) {
        if (properties.allowedUrlPrefixes().isEmpty() || value.chars().anyMatch(Character::isWhitespace)) {
            return false;
        }

        String lower = value.toLowerCase(Locale.ROOT);
        if (lower.contains("%2e") || lower.contains("%2f") || value.contains("\\")) {
            return false;
        }

        try {
            URI uri = new URI(value);
            if (!"https".equals(uri.getScheme()) || uri.getRawPath() == null) {
                return false;
            }
            // . 또는 .. 경로 조각은 접두어 밖(다른 계정·버킷)을 가리킬 수 있으므로 거절
            // (URI.normalize()는 도메인 루트 위로 올라가는 ..를 남겨 두므로 정규화 비교만으로는 못 막는다)
            for (String segment : uri.getRawPath().split("/")) {
                if (segment.equals(".") || segment.equals("..")) {
                    return false;
                }
            }
        } catch (URISyntaxException e) {
            return false;
        }

        return properties.allowedUrlPrefixes().stream()
                .anyMatch(prefix -> value.startsWith(prefix) && value.length() > prefix.length());
    }
}
