package com.example.paypulse.service.impl;

import com.example.paypulse.config.SeedMaintenanceProperties;
import com.example.paypulse.dto.SeedRefreshResponse;
import com.example.paypulse.exception.ApiException;
import com.example.paypulse.exception.ErrorCode;
import com.example.paypulse.seed.SeedDateShift;
import com.example.paypulse.seed.SeedUserReset;
import com.example.paypulse.service.SeedMaintenanceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;

@Service
public class SeedMaintenanceServiceImpl implements SeedMaintenanceService {

    private static final Logger log = LoggerFactory.getLogger(SeedMaintenanceServiceImpl.class);

    private final SeedDateShift seedDateShift;
    private final SeedUserReset seedUserReset;
    private final PasswordEncoder passwordEncoder;
    private final SeedMaintenanceProperties properties;
    private final Clock clock;

    public SeedMaintenanceServiceImpl(SeedDateShift seedDateShift, SeedUserReset seedUserReset,
                                      PasswordEncoder passwordEncoder, SeedMaintenanceProperties properties,
                                      Clock clock) {
        this.seedDateShift = seedDateShift;
        this.seedUserReset = seedUserReset;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    @Transactional
    public SeedRefreshResponse refresh(String token) {
        if (!properties.isEnabled()) {
            throw new ApiException(ErrorCode.NOT_FOUND);
        }
        if (token == null || !MessageDigest.isEqual(
                token.getBytes(StandardCharsets.UTF_8), properties.token().getBytes(StandardCharsets.UTF_8))) {
            throw new ApiException(ErrorCode.UNAUTHORIZED);
        }
        int movedTransactions = seedDateShift.moveNewestTo(clock.instant());
        int restoredUsers = seedUserReset.restore(passwordEncoder.encode(properties.testPassword()));
        log.info("Seed refresh moved {} transactions and restored {} users", movedTransactions, restoredUsers);
        return new SeedRefreshResponse(movedTransactions, restoredUsers);
    }
}
