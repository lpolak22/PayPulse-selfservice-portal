package com.example.paypulse.ui.outlets.details

import com.example.paypulse.domain.outlet.OutletDetails
import com.example.paypulse.domain.outlet.OutletError

sealed interface OutletDetailsUiState {
    data object Loading : OutletDetailsUiState
    data object NotFound : OutletDetailsUiState
    data class Error(val error: OutletError) : OutletDetailsUiState
    data class Loaded(val details: OutletDetails) : OutletDetailsUiState
}
