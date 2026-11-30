package com.cafeproject.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ClockConfig {

    // 서버가 어느 시간대(예: 배포 서버의 UTC)에서 돌든 14시 규칙은 한국 시간 기준으로 계산
    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("Asia/Seoul"));
    }
}
