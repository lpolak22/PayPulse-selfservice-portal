package com.example.paypulse.ui.reports.preview

import com.example.paypulse.core.report.Report
import com.example.paypulse.core.report.ReportFormat
import com.example.paypulse.ui.reports.GeneratedReportItem

sealed interface ReportPreviewUiState {
    data object Loading : ReportPreviewUiState
    data object NotFound : ReportPreviewUiState

    sealed interface Available : ReportPreviewUiState {
        val item: GeneratedReportItem
    }

    data class Found(
        override val item: GeneratedReportItem,
        val report: Report,
        val format: ReportFormat
    ) : Available

    data class FormatUnavailable(override val item: GeneratedReportItem) : Available
    data class PreviewUnavailable(override val item: GeneratedReportItem) : Available
    data class Failed(override val item: GeneratedReportItem) : Available
}
