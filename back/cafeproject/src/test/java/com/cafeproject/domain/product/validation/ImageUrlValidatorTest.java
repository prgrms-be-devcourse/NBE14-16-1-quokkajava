package com.cafeproject.domain.product.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ImageUrlValidatorTest {

    private final ImageUrlValidator emptyList = new ImageUrlValidator(new ImageUrlProperties(List.of(), null));
    private final ImageUrlValidator rootPrefix =
            new ImageUrlValidator(new ImageUrlProperties(List.of("https://placehold.co/"), null));

    @Test
    @DisplayName("허용 목록이 비어 있으면 우리 경로만 통과")
    void emptyAllowList() {
        assertTrue(emptyList.isValid(null, null));
        assertTrue(emptyList.isValid("/images/products/1.png", null));
        assertTrue(emptyList.isValid("/uploads/products/abc.png", null));
        assertFalse(emptyList.isValid("https://placehold.co/600x400.png", null));
    }

    @Test
    @DisplayName("도메인 루트를 허용해도 . .. 경로 조각과 인코딩된 점은 거절")
    void rootPrefixRejectsDotSegments() {
        assertTrue(rootPrefix.isValid("https://placehold.co/600x400.png", null));

        for (String bad : List.of(
                "https://placehold.co/../x.png",
                "https://placehold.co/a/../../x.png",
                "https://placehold.co/./x.png",
                "https://placehold.co/%2e%2e/x.png",
                "https://placehold.co/a%2fb.png",
                "https://placehold.co\\x.png",
                "https://placehold.co/a b.png",
                "https://placehold.co.evil.com/x.png")) {
            assertFalse(rootPrefix.isValid(bad, null), bad);
        }
    }
}
