package com.example.paypulse.ui.reports.preview

import com.example.paypulse.core.report.Report
import com.example.paypulse.core.report.ReportFormat
import com.example.paypulse.ui.reports.GeneratedReportItem

sealed interface ReportPreviewUiState {
    data class Found(val item: GeneratedReportItem, val report: Report, val format: ReportFormat) : ReportPreviewUiState
    data object NotFound : ReportPreviewUiState
}
