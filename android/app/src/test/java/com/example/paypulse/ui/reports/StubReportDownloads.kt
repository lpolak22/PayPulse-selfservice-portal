package com.example.paypulse.ui.reports

import com.example.paypulse.domain.report.ReportDownloads
import com.example.paypulse.domain.report.ReportSaveResult
import com.example.paypulse.domain.report.StoredReport

class StubReportDownloads(override val isAvailable: Boolean = true) : ReportDownloads {

    val saved = mutableListOf<StoredReport>()
    var result: ReportSaveResult? = null

    override suspend fun save(report: StoredReport): ReportSaveResult {
        saved += report
        return result ?: ReportSaveResult.Saved(report.details.fileName)
    }
}
