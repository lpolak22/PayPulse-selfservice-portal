package com.example.paypulse.service.impl;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

import java.util.List;
import java.util.Locale;
import java.util.Set;

final class AuditValueSanitizer {

    private static final List<String> SENSITIVE_NAME_PARTS = List.of("password", "token", "secret", "cardnumber");
    private static final Set<String> SENSITIVE_NAMES = Set.of("pan", "cvv", "cvc");

    private AuditValueSanitizer() {
    }

    static JsonNode sanitize(JsonNode node) {
        if (node instanceof ObjectNode object) {
            object.remove(object.propertyNames().stream().filter(AuditValueSanitizer::isSensitive).toList());
        }
        node.values().forEach(AuditValueSanitizer::sanitize);
        return node;
    }

    static boolean isSensitive(String propertyName) {
        String name = propertyName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
        return SENSITIVE_NAMES.contains(name) || SENSITIVE_NAME_PARTS.stream().anyMatch(name::contains);
    }
}
