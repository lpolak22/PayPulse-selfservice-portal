package com.example.paypulse.config;

import com.example.paypulse.seed.SeedDateShift;
import com.example.paypulse.seed.SeedUserReset;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcOperations;

@Configuration
@EnableConfigurationProperties(SeedMaintenanceProperties.class)
public class SeedMaintenanceConfig {

    @Bean
    public SeedDateShift seedDateShift(JdbcOperations jdbcOperations) {
        return new SeedDateShift(jdbcOperations);
    }

    @Bean
    public SeedUserReset seedUserReset(JdbcOperations jdbcOperations) {
        return new SeedUserReset(jdbcOperations);
    }
}
