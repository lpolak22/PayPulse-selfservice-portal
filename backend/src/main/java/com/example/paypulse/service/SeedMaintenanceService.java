package com.example.paypulse.service;

import com.example.paypulse.dto.SeedRefreshResponse;

public interface SeedMaintenanceService {

    SeedRefreshResponse refresh(String token);
}
