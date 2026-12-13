package com.example.paypulse.domain.outlet

sealed interface OutletDetailsResult {
    data class Success(val details: OutletDetails) : OutletDetailsResult
    data class Failure(val error: OutletError) : OutletDetailsResult
}
