package com.cafeproject.domain.product.validation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ImageUrlPropertiesTest {

    @Test
    @DisplayName("허용 목록 항목은 https://도메인/경로/ 형식만 받는다 (잘못 적으면 서버가 켜지지 않게)")
    void prefixFormat() {
        assertDoesNotThrow(() -> new ImageUrlProperties(List.of("https://res.cloudinary.com/demo/"), null));
        assertEquals(List.of(), new ImageUrlProperties(null, null).allowedUrlPrefixes());

        for (String bad : List.of(
                "http://res.cloudinary.com/demo/",   // https 아님
                "https://res.cloudinary.com/demo",   // / 로 끝나지 않음 → demox 같은 계정까지 통과할 수 있음
                "https://res.cloudinary.com",        // 도메인만
                "res.cloudinary.com/demo/")) {       // 프로토콜 없음
            assertThrows(IllegalStateException.class, () -> new ImageUrlProperties(List.of(bad), null), bad);
        }
    }
}
