package com.cafeproject.global.webMvc;

import com.cafeproject.global.globalExceptionHandler.BusinessException;
import com.cafeproject.global.globalExceptionHandler.CommonError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 관리자 API(/api/admin/**) 보호: 요청 헤더 X-Admin-Token이 설정한 토큰과 같아야 통과한다
 *
 * - 토큰은 app.admin.token(환경변수 ADMIN_TOKEN)으로 설정한다
 * - 토큰을 설정하지 않으면(개발·테스트 기본값) 검사하지 않는다 → 배포할 때 반드시 ADMIN_TOKEN을 넣는다
 * - 로그인 기능이 없는 과제 범위에서 쓰는 최소한의 보호 장치다
 */
@Component
public class AdminTokenInterceptor implements HandlerInterceptor {
    public static final String HEADER = "X-Admin-Token";

    private final byte[] adminToken;

    public AdminTokenInterceptor(@Value("${app.admin.token:}") String adminToken) {
        this.adminToken = adminToken.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 토큰 미설정이면 검사 안 함, CORS 사전 요청(OPTIONS)은 헤더 없이 오므로 통과
        if (adminToken.length == 0 || CorsUtils.isPreFlightRequest(request)) {
            return true;
        }

        String requestToken = request.getHeader(HEADER);
        // 시간 차이로 토큰을 추측하지 못하게 고정 시간 비교
        if (requestToken == null
                || !MessageDigest.isEqual(adminToken, requestToken.getBytes(StandardCharsets.UTF_8))) {
            throw new BusinessException(CommonError.UNAUTHORIZED);
        }
        return true;
    }
}
