package com.cafeproject.global.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

// @Async 켜기: 알림(SSE, Discord)을 주문 요청과 다른 스레드에서 처리 → 알림이 느리거나 실패해도 주문 응답은 바로 간다
@Slf4j
@Configuration
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

    // 알림용 스레드 풀: 개수와 대기열을 제한해서 알림이 몰려도 서버 자원을 다 쓰지 않게
    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("notify-");
        executor.initialize();
        return executor;
    }

    // @Async 메서드의 예외는 호출한 쪽으로 오지 않는다 → 로그로라도 남긴다
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, params) ->
                log.error("비동기 처리 실패: {}", method.getName(), ex);
    }
}
