package com.example.paypulse.ui.reports

import com.example.paypulse.core.report.ReportFormat
import com.example.paypulse.core.report.ReportPeriod
import com.example.paypulse.core.report.ReportType
import com.example.paypulse.domain.report.ReportFileDetails
import com.example.paypulse.report.fake.FakeReportFormat
import com.example.paypulse.ui.merchants.StubMerchantRepository
import com.example.paypulse.ui.outlets.StubOutletRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class ReportsTestEnvironment {

    val reportRepository = StubReportRepository()
    val generatedReports = StubGeneratedReportRepository()
    var downloads = StubReportDownloads()
    var formats: List<ReportFormat> = listOf(FakeReportFormat())

    fun openedViewModel(scope: TestScope): ReportsViewModel = ReportsViewModel(
        clock = Clock.fixed(Instant.parse("2026-11-25T10:00:00Z"), ZoneOffset.UTC),
        merchantRepository = StubMerchantRepository(),
        outletRepository = StubOutletRepository(),
        reportRepository = reportRepository,
        generatedReports = generatedReports,
        downloads = downloads,
        formats = formats,
        exportDispatcher = StandardTestDispatcher(scope.testScheduler)
    ).also { scope.advanceUntilIdle() }

    fun generate(scope: TestScope, viewModel: ReportsViewModel, outletId: Long? = null) {
        viewModel.onEvent(ReportsEvent.MerchantSelected(1))
        scope.advanceUntilIdle()
        viewModel.onEvent(ReportsEvent.OutletSelected(outletId))
        viewModel.onEvent(ReportsEvent.GenerateClicked)
        scope.advanceUntilIdle()
    }

    companion object {
        val week = ReportPeriod(LocalDate.of(2026, 11, 23), LocalDate.of(2026, 11, 29))

        fun details(formatId: String? = "fake", merchantId: Long? = 1, outletIds: Set<Long> = emptySet()) =
            ReportFileDetails(
                fileName = "report_weekly_2026-11-23_2026-11-29.txt",
                mimeType = "text/plain",
                formatLabel = "Fake",
                type = ReportType.WEEKLY,
                period = week,
                merchantName = "Trgovac 1",
                outletName = null,
                formatId = formatId,
                merchantId = merchantId,
                outletIds = outletIds
            )
    }
}
