package com.example.paypulse.domain.report

import com.example.paypulse.core.report.Report

sealed interface ReportResult {
    data class Success(val report: Report) : ReportResult
    data object NoData : ReportResult
    data class Failed(val error: ReportError) : ReportResult
}
