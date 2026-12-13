package com.example.paypulse.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "seed.maintenance")
public record SeedMaintenanceProperties(String token, String testPassword) {

    public boolean isEnabled() {
        return token != null && !token.isBlank() && testPassword != null && !testPassword.isBlank();
    }

    @Override
    public String toString() {
        return "SeedMaintenanceProperties[token=" + (token == null || token.isBlank() ? "<missing>" : "***")
                + ", testPassword=***]";
    }
}
