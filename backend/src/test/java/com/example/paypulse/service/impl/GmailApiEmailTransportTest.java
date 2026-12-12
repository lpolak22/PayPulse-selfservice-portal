package com.example.paypulse.service.impl;

import com.example.paypulse.config.EmailProperties;
import com.example.paypulse.config.GmailApiProperties;
import com.example.paypulse.dto.email.OutgoingEmail;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailSendException;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GmailApiEmailTransportTest {

    private static final String TOKEN_URI = "https://oauth2.example.test/token";
    private static final String SEND_URI = "https://gmail.example.test/send";
    private static final EmailProperties EMAIL =
            new EmailProperties("paypulse@example.test", "PayPulse", 3, Duration.ZERO);
    private static final OutgoingEmail ACTIVATION = new OutgoingEmail("ana@example.test", "activation",
            "Set your password", "<p>Hi Ana</p>", "Hi Ana");

    private final MutableClock clock = new MutableClock(Instant.parse("2026-12-12T10:00:00Z"));
    private MockRestServiceServer server;
    private GmailApiEmailTransport transport;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        transport = new GmailApiEmailTransport(builder, EMAIL, properties("refresh-1"), clock);
    }

    @Test
    void theMessageIsSentAsRawMimeWithAFreshAccessToken() {
        AtomicReference<String> raw = new AtomicReference<>();
        expectToken("access-1", 3600);
        server.expect(once(), requestTo(SEND_URI))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer access-1"))
                .andExpect(request -> raw.set(((MockClientHttpRequest) request).getBodyAsString()))
                .andRespond(withSuccess("{\"id\":\"1\"}", MediaType.APPLICATION_JSON));

        transport.deliver(ACTIVATION);

        server.verify();
        String encoded = raw.get().replaceAll(".*\"raw\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String mime = new String(Base64.getUrlDecoder().decode(encoded), StandardCharsets.UTF_8);
        assertThat(mime)
                .contains("To: ana@example.test")
                .contains("Subject: Set your password")
                .contains("paypulse@example.test")
                .contains("multipart/alternative")
                .contains("Hi Ana")
                .contains("<p>Hi Ana</p>");
    }

    @Test
    void theAccessTokenIsReusedUntilItIsAboutToExpire() {
        expectToken("access-1", 3600);
        expectSend("access-1");
        expectSend("access-1");
        expectToken("access-2", 3600);
        expectSend("access-2");

        transport.deliver(ACTIVATION);
        clock.advance(Duration.ofMinutes(30));
        transport.deliver(ACTIVATION);
        clock.advance(Duration.ofMinutes(29));
        transport.deliver(ACTIVATION);

        server.verify();
    }

    @Test
    void aRejectedAccessTokenIsDroppedSoTheNextAttemptGetsANewOne() {
        expectToken("access-1", 3600);
        server.expect(once(), requestTo(SEND_URI)).andRespond(withStatus(HttpStatus.UNAUTHORIZED));
        expectToken("access-2", 3600);
        expectSend("access-2");

        assertThatThrownBy(() -> transport.deliver(ACTIVATION)).isInstanceOf(MailSendException.class);
        transport.deliver(ACTIVATION);

        server.verify();
    }

    @Test
    void aRefusedRefreshTokenIsReportedAsAnAuthenticationProblem() {
        server.expect(once(), requestTo(TOKEN_URI))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"error\":\"invalid_grant\"}"));

        assertThatThrownBy(() -> transport.deliver(ACTIVATION)).isInstanceOf(MailAuthenticationException.class);
    }

    @Test
    void theTransportRefusesToStartWithoutCredentials() {
        assertThatThrownBy(() -> new GmailApiEmailTransport(RestClient.builder(), EMAIL, properties(""), clock))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("GMAIL_REFRESH_TOKEN");
    }

    private void expectToken(String accessToken, long expiresIn) {
        server.expect(once(), requestTo(TOKEN_URI))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(content().formDataContains(java.util.Map.of(
                        "grant_type", "refresh_token", "refresh_token", "refresh-1", "client_id", "client-id")))
                .andRespond(withSuccess("{\"access_token\":\"" + accessToken + "\",\"expires_in\":" + expiresIn
                        + ",\"token_type\":\"Bearer\"}", MediaType.APPLICATION_JSON));
    }

    private void expectSend(String accessToken) {
        server.expect(once(), requestTo(SEND_URI))
                .andExpect(header("Authorization", "Bearer " + accessToken))
                .andRespond(withSuccess("{\"id\":\"1\"}", MediaType.APPLICATION_JSON));
    }

    private static GmailApiProperties properties(String refreshToken) {
        return new GmailApiProperties("client-id", "client-secret", refreshToken, TOKEN_URI, SEND_URI,
                Duration.ofSeconds(5), Duration.ofSeconds(15));
    }

    private static final class MutableClock extends Clock {

        private Instant now;

        private MutableClock(Instant now) {
            this.now = now;
        }

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
