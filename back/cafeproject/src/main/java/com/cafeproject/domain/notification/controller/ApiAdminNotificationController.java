package com.cafeproject.domain.notification.controller;

import com.cafeproject.domain.notification.service.AdminNotificationService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

// 관리자 실시간 알림 구독 (#209): 관리자 화면이 열려 있는 동안 연결을 유지하고, 새 주문이 생기면 이 통로로 받는다
// (현재 관리자 인증이 없어 누구나 구독 가능 → 인증이 생기면 함께 막아야 함)
@RestController
@RequestMapping("/api/admin/notifications")
@RequiredArgsConstructor
public class ApiAdminNotificationController {

    private final AdminNotificationService adminNotificationService;

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "관리자 실시간 알림 구독 (SSE)")
    public SseEmitter stream() {
        return adminNotificationService.subscribe();
    }
}
