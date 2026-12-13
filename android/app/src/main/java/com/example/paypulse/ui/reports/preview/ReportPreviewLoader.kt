package com.example.paypulse.ui.reports.preview

import com.example.paypulse.core.report.Report
import com.example.paypulse.core.report.ReportFilter
import com.example.paypulse.core.report.ReportFormat
import com.example.paypulse.domain.report.GeneratedReportRepository
import com.example.paypulse.domain.report.ReportError
import com.example.paypulse.domain.report.ReportRepository
import com.example.paypulse.domain.report.ReportResult
import com.example.paypulse.domain.report.StoredReport
import com.example.paypulse.ui.reports.GeneratedReportItem
import com.example.paypulse.ui.reports.toItem

class ReportPreviewLoader(
    private val generatedReports: GeneratedReportRepository,
    private val reportRepository: ReportRepository,
    private val formats: List<ReportFormat>
) {
    private val loadedReports = mutableMapOf<String, Report>()

    fun keep(id: String, report: Report) {
        loadedReports[id] = report
    }

    suspend fun load(id: String): ReportPreviewUiState {
        val stored = generatedReports.find(id) ?: return ReportPreviewUiState.NotFound
        val item = stored.toItem()
        val filter = stored.details.toFilter()
        if (stored.details.formatId == null || filter == null) return ReportPreviewUiState.PreviewUnavailable(item)
        val format = formats.find { it.id == stored.details.formatId }
            ?: return ReportPreviewUiState.FormatUnavailable(item)
        return when (val result = loadReport(stored, filter)) {
            is ReportResult.Success -> ReportPreviewUiState.Found(item = item, report = result.report, format = format)
            ReportResult.NoData -> ReportPreviewUiState.PreviewUnavailable(item)
            is ReportResult.Failed -> failedState(result.error, item)
        }
    }

    private suspend fun loadReport(stored: StoredReport, filter: ReportFilter): ReportResult {
        loadedReports[stored.id]?.let { return ReportResult.Success(it) }
        val result = reportRepository.load(filter)
        if (result !is ReportResult.Success) return result
        val report = result.report.generatedWhen(stored)
        keep(stored.id, report)
        return ReportResult.Success(report)
    }

    private fun failedState(error: ReportError, item: GeneratedReportItem): ReportPreviewUiState = when (error) {
        ReportError.NOT_FOUND -> ReportPreviewUiState.PreviewUnavailable(item)
        else -> ReportPreviewUiState.Failed(item)
    }

    private fun Report.generatedWhen(stored: StoredReport): Report =
        copy(header = header.copy(generatedAt = stored.createdAt))
}
