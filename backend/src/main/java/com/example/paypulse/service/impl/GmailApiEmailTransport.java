package com.example.paypulse.service.impl;

import com.example.paypulse.config.EmailProperties;
import com.example.paypulse.config.GmailApiProperties;
import com.example.paypulse.dto.email.OutgoingEmail;
import com.example.paypulse.service.EmailTransport;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.MailSendException;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Properties;

@Component
@ConditionalOnProperty(name = "email.transport", havingValue = "gmail-api")
public class GmailApiEmailTransport implements EmailTransport {

    private static final Duration EXPIRY_MARGIN = Duration.ofMinutes(1);

    private final RestClient restClient;
    private final EmailProperties emailProperties;
    private final GmailApiProperties gmail;
    private final Clock clock;

    private String accessToken;
    private Instant accessTokenExpiresAt = Instant.MIN;

    @Autowired
    public GmailApiEmailTransport(EmailProperties emailProperties, GmailApiProperties gmail, Clock clock) {
        this(RestClient.builder().requestFactory(requestFactory(gmail)), emailProperties, gmail, clock);
    }

    GmailApiEmailTransport(RestClient.Builder builder, EmailProperties emailProperties, GmailApiProperties gmail,
                           Clock clock) {
        if (!gmail.isConfigured()) {
            throw new IllegalStateException(
                    "EMAIL_TRANSPORT=gmail-api needs GMAIL_CLIENT_ID, GMAIL_CLIENT_SECRET and GMAIL_REFRESH_TOKEN");
        }
        this.restClient = builder.build();
        this.emailProperties = emailProperties;
        this.gmail = gmail;
        this.clock = clock;
    }

    @Override
    public void deliver(OutgoingEmail email) {
        String raw = encode(email);
        try {
            restClient.post()
                    .uri(gmail.sendUri())
                    .headers(headers -> headers.setBearerAuth(accessToken()))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("raw", raw))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 401) {
                forgetAccessToken();
            }
            throw new MailSendException("Gmail API returned " + exception.getStatusCode().value(), exception);
        } catch (RestClientException exception) {
            throw new MailSendException("Gmail API request failed", exception);
        }
    }

    private String encode(OutgoingEmail email) {
        try {
            MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
            MimeEmails.fill(message, email, emailProperties);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            message.writeTo(out);
            return Base64.getUrlEncoder().encodeToString(out.toByteArray());
        } catch (MessagingException | IOException exception) {
            throw new MailPreparationException("Could not build the email message", exception);
        }
    }

    private synchronized String accessToken() {
        if (accessToken == null || !clock.instant().isBefore(accessTokenExpiresAt.minus(EXPIRY_MARGIN))) {
            refreshAccessToken();
        }
        return accessToken;
    }

    private synchronized void forgetAccessToken() {
        accessToken = null;
    }

    private void refreshAccessToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", gmail.clientId());
        form.add("client_secret", gmail.clientSecret());
        form.add("refresh_token", gmail.refreshToken());
        form.add("grant_type", "refresh_token");
        TokenResponse response;
        try {
            response = restClient.post()
                    .uri(gmail.tokenUri())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(TokenResponse.class);
        } catch (RestClientResponseException exception) {
            throw new MailAuthenticationException(
                    "Google refused the refresh token (" + exception.getStatusCode().value() + ")", exception);
        } catch (RestClientException exception) {
            throw new MailSendException("Could not reach the Google token endpoint", exception);
        }
        if (response == null || response.accessToken() == null) {
            throw new MailAuthenticationException("Google returned no access token");
        }
        accessToken = response.accessToken();
        accessTokenExpiresAt = clock.instant().plusSeconds(response.expiresIn());
    }

    private static JdkClientHttpRequestFactory requestFactory(GmailApiProperties gmail) {
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(gmail.connectTimeout()).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(gmail.readTimeout());
        return factory;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record TokenResponse(@JsonProperty("access_token") String accessToken,
                         @JsonProperty("expires_in") long expiresIn) {
    }
}
