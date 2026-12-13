package com.example.paypulse.domain.report

sealed interface GenerationResult {
    data class Generated(val generated: GeneratedReport) : GenerationResult
    data object NoData : GenerationResult
    data object Failed : GenerationResult
}
