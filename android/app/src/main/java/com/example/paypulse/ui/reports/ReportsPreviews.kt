package com.example.paypulse.ui.reports

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.paypulse.core.report.ReportType
import com.example.paypulse.domain.report.periodContaining
import com.example.paypulse.ui.theme.PayPulseTheme
import java.time.LocalDate

private val previewToday = LocalDate.of(2026, 12, 1)

private fun previewState(
    merchants: ReportOptions = ReportOptions.Loaded(ReportsSampleData.merchants),
    selectedMerchantId: Long? = null,
    outlets: ReportOptions = ReportOptions.Loaded(emptyList()),
    formats: List<ReportFormatOption> = ReportsSampleData.formats,
    generation: ReportGeneration = ReportGeneration.Idle,
    reports: List<GeneratedReportItem> = emptyList()
) = ReportsUiState(
    today = previewToday,
    type = ReportType.WEEKLY,
    period = ReportType.WEEKLY.periodContaining(previewToday),
    merchants = merchants,
    selectedMerchantId = selectedMerchantId,
    outlets = outlets,
    formats = formats,
    selectedFormatId = formats.firstOrNull()?.id,
    generation = generation,
    reports = reports
)

private fun selectedMerchantState(
    generation: ReportGeneration = ReportGeneration.Idle,
    outlets: ReportOptions = ReportOptions.Loaded(ReportsSampleData.outlets.getValue(1L))
) = previewState(
    selectedMerchantId = 1L,
    outlets = outlets,
    generation = generation,
    reports = ReportsSampleData.reports(previewToday)
)

@PreviewLightDark
@Composable
private fun ReportsEmptyPreview() = ReportsPreview(previewState())

@PreviewLightDark
@Composable
private fun ReportsFilledPreview() = ReportsPreview(selectedMerchantState())

@PreviewLightDark
@Composable
private fun ReportsGeneratingPreview() = ReportsPreview(selectedMerchantState(generation = ReportGeneration.Generating))

@PreviewLightDark
@Composable
private fun ReportsNoDataPreview() = ReportsPreview(selectedMerchantState(generation = ReportGeneration.NoData))

@PreviewLightDark
@Composable
private fun ReportsErrorPreview() = ReportsPreview(selectedMerchantState(generation = ReportGeneration.Failed))

@PreviewLightDark
@Composable
private fun ReportsNoFormatsPreview() = ReportsPreview(
    previewState(
        selectedMerchantId = 1L,
        outlets = ReportOptions.Loaded(ReportsSampleData.outlets.getValue(1L)),
        formats = emptyList()
    )
)

@PreviewLightDark
@Composable
private fun ReportsMerchantsLoadingPreview() = ReportsPreview(previewState(merchants = ReportOptions.Loading))

@PreviewLightDark
@Composable
private fun ReportsMerchantsErrorPreview() = ReportsPreview(previewState(merchants = ReportOptions.Failed))

@PreviewLightDark
@Composable
private fun ReportsOutletsLoadingPreview() = ReportsPreview(selectedMerchantState(outlets = ReportOptions.Loading))

@PreviewLightDark
@Composable
private fun ReportsOutletsErrorPreview() = ReportsPreview(selectedMerchantState(outlets = ReportOptions.Failed))

@Composable
private fun ReportsPreview(state: ReportsUiState) {
    PayPulseTheme {
        ReportsScreen(state = state, onEvent = {})
    }
}
