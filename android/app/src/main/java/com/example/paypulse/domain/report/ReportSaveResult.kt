package com.example.paypulse.domain.report

sealed interface ReportSaveResult {
    data class Saved(val fileName: String) : ReportSaveResult
    data object Failed : ReportSaveResult
}
