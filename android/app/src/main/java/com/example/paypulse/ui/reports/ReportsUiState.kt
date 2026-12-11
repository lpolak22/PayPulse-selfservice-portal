package com.example.paypulse.ui.reports

import com.example.paypulse.core.report.ReportPeriod
import com.example.paypulse.core.report.ReportType
import com.example.paypulse.domain.report.StoredReport
import java.time.LocalDate

data class ReportsUiState(
    val today: LocalDate,
    val type: ReportType,
    val period: ReportPeriod,
    val merchants: ReportOptions = ReportOptions.Loading,
    val selectedMerchantId: Long? = null,
    val outlets: ReportOptions = ReportOptions.Loaded(emptyList()),
    val selectedOutletId: Long? = null,
    val formats: List<ReportFormatOption> = emptyList(),
    val selectedFormatId: String? = null,
    val generation: ReportGeneration = ReportGeneration.Idle,
    val reports: List<GeneratedReportItem> = emptyList(),
    val canSaveToDownloads: Boolean = true,
    val message: ReportMessage? = null,
    val reportToShare: StoredReport? = null
) {
    val isGenerating: Boolean
        get() = generation == ReportGeneration.Generating

    val canGenerate: Boolean
        get() = selectedMerchantId != null && selectedFormatId != null && !isGenerating
}

sealed interface ReportOptions {
    data object Loading : ReportOptions
    data object Failed : ReportOptions
    data class Loaded(val options: List<ReportFilterOption>) : ReportOptions
}

enum class ReportGeneration { Idle, Generating, NoData, Failed }
