package com.example.paypulse.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

class AuditValueSanitizerTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @ParameterizedTest
    @ValueSource(strings = {"password", "newPassword", "password_hash", "passwordHash", "token",
            "accessToken", "refresh_token", "activationToken", "totpSecret", "secret", "cardNumber",
            "card_number", "PAN", "cvv", "cvc"})
    void sensitivePropertiesAreRecognised(String name) {
        assertThat(AuditValueSanitizer.isSensitive(name)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"email", "role", "status", "firstName", "company", "panel", "reason",
            "failedAttempts", "lockedUntil"})
    void ordinaryPropertiesAreKept(String name) {
        assertThat(AuditValueSanitizer.isSensitive(name)).isFalse();
    }

    @Test
    void removesSensitivePropertiesAtEveryLevel() {
        JsonNode sanitized = sanitize("""
                {"email": "ana@example.com", "password": "Secret123!", "refreshToken": "abc",
                 "card": {"cardNumber": "4111111111111111", "brand": "VISA"},
                 "history": [{"passwordHash": "$2a$10$x", "role": "USER"}]}""");

        assertThat(sanitized).isEqualTo(tree("""
                {"email": "ana@example.com", "card": {"brand": "VISA"}, "history": [{"role": "USER"}]}"""));
    }

    @Test
    void leavesValuesWithoutSensitivePropertiesUnchanged() {
        String json = """
                {"role": "ADMIN", "tags": ["a", "b"], "count": 3}""";

        assertThat(sanitize(json)).isEqualTo(tree(json));
    }

    private JsonNode sanitize(String json) {
        return AuditValueSanitizer.sanitize(tree(json));
    }

    private JsonNode tree(String json) {
        return jsonMapper.readTree(json);
    }
}
