package com.example.paypulse.controller;

import com.example.paypulse.dto.SeedRefreshResponse;
import com.example.paypulse.service.SeedMaintenanceService;
import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Hidden
@RestController
@RequestMapping("/api/maintenance/seed/refresh")
public class SeedMaintenanceController {

    static final String TOKEN_HEADER = "X-Maintenance-Token";

    private final SeedMaintenanceService seedMaintenanceService;

    public SeedMaintenanceController(SeedMaintenanceService seedMaintenanceService) {
        this.seedMaintenanceService = seedMaintenanceService;
    }

    @PostMapping
    public ResponseEntity<SeedRefreshResponse> refresh(
            @RequestHeader(name = TOKEN_HEADER, required = false) String token) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(seedMaintenanceService.refresh(token));
    }
}
