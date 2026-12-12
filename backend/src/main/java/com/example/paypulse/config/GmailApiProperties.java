package com.example.paypulse.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "email.gmail")
public record GmailApiProperties(
        String clientId,
        String clientSecret,
        String refreshToken,
        String tokenUri,
        String sendUri,
        Duration connectTimeout,
        Duration readTimeout
) {

    public boolean isConfigured() {
        return hasText(clientId) && hasText(clientSecret) && hasText(refreshToken);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    @Override
    public String toString() {
        return "GmailApiProperties[clientId=" + clientId + ", clientSecret=***, refreshToken=***, tokenUri="
                + tokenUri + ", sendUri=" + sendUri + "]";
    }
}
