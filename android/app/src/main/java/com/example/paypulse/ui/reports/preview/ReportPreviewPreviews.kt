package com.example.paypulse.ui.reports.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.paypulse.report.fake.FakeReportFormat
import com.example.paypulse.report.fake.SampleReport
import com.example.paypulse.ui.reports.GeneratedReportItem
import com.example.paypulse.ui.theme.PayPulseTheme

private val sampleReport = SampleReport.weekly
private val fakeFormat = FakeReportFormat()

private val sampleItem = GeneratedReportItem(
    id = "1",
    formatLabel = fakeFormat.label,
    type = sampleReport.header.type,
    period = sampleReport.header.period,
    merchantName = sampleReport.header.merchant.name,
    outletName = sampleReport.header.outlets.single().name,
    sizeBytes = 214
)

@PreviewLightDark
@Composable
private fun ReportPreviewFoundPreview() = ReportPreviewPreview(
    ReportPreviewUiState.Found(item = sampleItem, report = sampleReport, format = fakeFormat)
)

@PreviewLightDark
@Composable
private fun ReportPreviewLoadingPreview() = ReportPreviewPreview(ReportPreviewUiState.Loading)

@PreviewLightDark
@Composable
private fun ReportPreviewFailedPreview() = ReportPreviewPreview(ReportPreviewUiState.Failed(sampleItem))

@PreviewLightDark
@Composable
private fun ReportPreviewFormatUnavailablePreview() =
    ReportPreviewPreview(ReportPreviewUiState.FormatUnavailable(sampleItem))

@PreviewLightDark
@Composable
private fun ReportPreviewUnavailablePreview() =
    ReportPreviewPreview(ReportPreviewUiState.PreviewUnavailable(sampleItem))

@PreviewLightDark
@Composable
private fun ReportPreviewNotFoundPreview() = ReportPreviewPreview(ReportPreviewUiState.NotFound)

@Composable
private fun ReportPreviewPreview(state: ReportPreviewUiState) {
    PayPulseTheme {
        ReportPreviewScreen(state = state, canSaveToDownloads = true, onEvent = {}, onBackClick = {})
    }
}
