package com.example.paypulse.ui.reports

import com.example.paypulse.core.report.ReportType
import java.time.LocalDate

sealed interface ReportsEvent {
    data object MenuClicked : ReportsEvent
    data class MerchantSelected(val id: Long) : ReportsEvent
    data class OutletSelected(val id: Long?) : ReportsEvent
    data class TypeSelected(val type: ReportType) : ReportsEvent
    data class PeriodDateSelected(val date: LocalDate) : ReportsEvent
    data class FormatSelected(val id: String) : ReportsEvent
    data object GenerateClicked : ReportsEvent
    data object RetryGenerate : ReportsEvent
    data object RetryMerchants : ReportsEvent
    data object RetryOutlets : ReportsEvent
    data class ReportClicked(val id: String) : ReportsEvent
    data class PreviewOpened(val id: String) : ReportsEvent
    data object RetryPreview : ReportsEvent
    data class SaveClicked(val id: String) : ReportsEvent
    data class ShareClicked(val id: String) : ReportsEvent
    data class ShareFinished(val opened: Boolean) : ReportsEvent
    data object MessageShown : ReportsEvent
}
