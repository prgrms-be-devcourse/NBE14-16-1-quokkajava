package com.cafeproject.domain.notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// 관리자 실시간 알림 (#209): 연결된 관리자 브라우저(SseEmitter) 목록을 관리하고, 모두에게 메시지를 보낸다
@Slf4j
@Service
public class AdminNotificationService {

    private static final long TIMEOUT_MS = 30 * 60 * 1000L; // 30분 (끊기면 브라우저 EventSource가 자동 재연결)

    // 알림 스레드(notify-)가 도는 동안 다른 요청이 추가·삭제해도 안전한 목록
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    // 관리자 한 명(브라우저 창 하나)의 연결 통로를 만든다
    public SseEmitter subscribe() {
        SseEmitter emitter = new SseEmitter(TIMEOUT_MS);
        emitters.add(emitter);

        // 창 닫기, 시간 초과, 에러 → 목록에서 빼기 (안 빼면 죽은 연결이 쌓인다)
        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError(e -> emitters.remove(emitter));

        // 첫 이벤트를 보내야 연결이 확정된다
        send(emitter, "connected", "ok");
        return emitter;
    }

    // 연결된 모든 관리자에게 보내기
    public void sendToAll(String eventName, Object data) {
        emitters.forEach(emitter -> send(emitter, eventName, data));
    }

    // 지금 연결된 관리자 수 (테스트·확인용)
    public int connectionCount() {
        return emitters.size();
    }

    private void send(SseEmitter emitter, String eventName, Object data) {
        try {
            emitter.send(SseEmitter.event().name(eventName).data(data));
        } catch (IOException | IllegalStateException e) {
            // 이미 닫힌 창: 목록에서 빼고 넘어간다 (다른 관리자에게는 계속 보낸다)
            emitters.remove(emitter);
            log.debug("SSE 전송 실패, 연결 제거: {}", e.getMessage());
        }
    }
}
