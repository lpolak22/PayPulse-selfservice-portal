package com.example.paypulse.ui.reports

import com.example.paypulse.core.report.ReportFilter
import com.example.paypulse.domain.report.ReportRepository
import com.example.paypulse.domain.report.ReportResult
import com.example.paypulse.report.fake.SampleReport

class StubReportRepository : ReportRepository {

    val filters = mutableListOf<ReportFilter>()
    var result: ReportResult = ReportResult.Success(SampleReport.weekly)

    override suspend fun load(filter: ReportFilter): ReportResult {
        filters += filter
        return result
    }
}
