package com.example.paypulse.data.report

import com.example.paypulse.core.report.Report
import com.example.paypulse.core.report.ReportFilter
import com.example.paypulse.domain.report.ReportRepository
import com.example.paypulse.domain.report.ReportResult
import com.example.paypulse.report.fake.SampleReport
import kotlinx.coroutines.delay

private const val FAKE_NETWORK_DELAY_MS = 800L

class FakeReportRepository : ReportRepository {

    override suspend fun load(filter: ReportFilter): ReportResult {
        delay(FAKE_NETWORK_DELAY_MS)
        return ReportResult.Success(sampleFor(filter))
    }

    private fun sampleFor(filter: ReportFilter): Report = with(SampleReport.weekly) {
        copy(
            header = header.copy(
                type = filter.type,
                period = filter.period,
                merchant = header.merchant.copy(id = filter.merchantId)
            )
        )
    }
}
