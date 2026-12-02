package com.cafeproject.domain.notification.listener;

import com.cafeproject.domain.order.event.OrderCreatedEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;

// #222 Discord 알림: 실제 Discord 대신 가짜 서버(MockRestServiceServer)로 "무엇을 보냈는지"만 확인한다
// 스프링을 띄우지 않는 단위 테스트 (리스너를 직접 만들어 메서드를 부른다)
class DiscordOrderNotificationListenerTest {

    private static final String WEBHOOK_URL = "https://discord.test/api/webhooks/1/abc";

    private RestClient.Builder builder;
    private MockRestServiceServer discord;

    @BeforeEach
    void setUp() {
        builder = RestClient.builder();
        discord = MockRestServiceServer.bindTo(builder).build(); // 이 builder로 만든 RestClient의 요청을 가로챈다
    }

    @Test
    @DisplayName("새 주문이면 Webhook 주소로 주문 정보를 담은 메시지를 POST 한다")
    void send_newOrder() {
        discord.expect(requestTo(WEBHOOK_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").value("🛒 새 주문 #33 | order@example.com | 10,000원 | 12월 2일 배송"))
                .andRespond(withNoContent()); // Discord는 성공하면 204

        new DiscordOrderNotificationListener(builder, WEBHOOK_URL).onOrderCreated(event(false));

        discord.verify(); // 위 요청이 정확히 한 번 왔는지
    }

    @Test
    @DisplayName("합쳐진 주문이면 '기존 주문에 합쳐짐'으로 보낸다")
    void message_merged() {
        assertThat(DiscordOrderNotificationListener.message(event(true)))
                .startsWith("🔁 기존 주문에 합쳐짐 #33");
    }

    @Test
    @DisplayName("Webhook 주소가 비어 있으면 아무 요청도 보내지 않는다")
    void skip_whenUrlBlank() {
        new DiscordOrderNotificationListener(builder, "").onOrderCreated(event(false));

        discord.verify(); // 기대한 요청이 없으므로, 요청이 오면 실패한다
    }

    @Test
    @DisplayName("Discord가 실패(500)해도 예외를 밖으로 던지지 않는다 (주문에 영향 없음)")
    void noThrow_whenDiscordFails() {
        discord.expect(requestTo(WEBHOOK_URL)).andRespond(withServerError());

        assertThatCode(() -> new DiscordOrderNotificationListener(builder, WEBHOOK_URL).onOrderCreated(event(false)))
                .doesNotThrowAnyException();
        discord.verify();
    }

    private OrderCreatedEvent event(boolean merged) {
        return new OrderCreatedEvent(33L, "order@example.com", "서울시 강남구 테헤란로 1",
                10000, LocalDate.of(2026, 12, 2), merged);
    }
}
