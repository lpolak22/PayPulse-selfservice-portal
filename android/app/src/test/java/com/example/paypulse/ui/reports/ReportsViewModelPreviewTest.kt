package com.example.paypulse.ui.reports

import com.example.paypulse.MainDispatcherRule
import com.example.paypulse.core.report.ReportFilter
import com.example.paypulse.core.report.ReportType
import com.example.paypulse.domain.report.ReportError
import com.example.paypulse.domain.report.ReportResult
import com.example.paypulse.domain.report.StoredReport
import com.example.paypulse.report.fake.SampleReport
import com.example.paypulse.ui.reports.ReportsTestEnvironment.Companion.details
import com.example.paypulse.ui.reports.ReportsTestEnvironment.Companion.week
import com.example.paypulse.ui.reports.preview.ReportPreviewUiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ReportsViewModelPreviewTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val environment = ReportsTestEnvironment()
    private val reportRepository = environment.reportRepository

    private fun TestScope.restoredPreview(report: StoredReport): ReportsViewModel =
        environment.openedViewModel(this).also {
            it.onEvent(ReportsEvent.PreviewOpened(report.id))
            advanceUntilIdle()
        }

    @Test
    fun generatedReport_isPreviewedWithoutLoadingItAgain() = runTest {
        val viewModel = environment.openedViewModel(this)
        environment.generate(this, viewModel)

        viewModel.onEvent(ReportsEvent.ReportClicked("stored-1"))
        advanceUntilIdle()

        val preview = viewModel.previewState.value as ReportPreviewUiState.Found
        assertEquals(SampleReport.weekly, preview.report)
        assertEquals("fake", preview.format.id)
        assertEquals(1, reportRepository.filters.size)
    }

    @Test
    fun afterARestart_theReportIsLoadedWithItsFilterAndKeepsItsCreationTime() = runTest {
        val stored = environment.generatedReports.add(details(merchantId = 7, outletIds = setOf(3)))

        val preview = restoredPreview(stored).previewState.value as ReportPreviewUiState.Found

        assertEquals(ReportFilter(ReportType.WEEKLY, week, merchantId = 7, outletIds = setOf(3)), reportRepository.filters.single())
        assertEquals(stored.createdAt, preview.report.header.generatedAt)
        assertEquals(stored.toItem(), preview.item)
    }

    @Test
    fun openingTheSamePreviewAgain_doesNotReloadIt() = runTest {
        val stored = environment.generatedReports.add(details())
        val viewModel = restoredPreview(stored)

        viewModel.onEvent(ReportsEvent.PreviewOpened(stored.id))

        assertTrue(viewModel.previewState.value is ReportPreviewUiState.Found)
        assertEquals(1, reportRepository.filters.size)
    }

    @Test
    fun openingAnotherReport_showsLoadingInsteadOfThePreviousPreview() = runTest {
        val viewModel = restoredPreview(environment.generatedReports.add(details()))
        val other = environment.generatedReports.add(details(merchantId = 2))

        viewModel.onEvent(ReportsEvent.ReportClicked(other.id))
        assertEquals(ReportPreviewUiState.Loading, viewModel.previewState.value)
        advanceUntilIdle()

        assertEquals(other.toItem(), (viewModel.previewState.value as ReportPreviewUiState.Found).item)
    }

    @Test
    fun failedReload_showsTheErrorAndRetryLoadsThePreview() = runTest {
        reportRepository.result = ReportResult.Failed(ReportError.NETWORK)
        val stored = environment.generatedReports.add(details())
        val viewModel = restoredPreview(stored)
        assertEquals(ReportPreviewUiState.Failed(stored.toItem()), viewModel.previewState.value)

        reportRepository.result = ReportResult.Success(SampleReport.weekly)
        viewModel.onEvent(ReportsEvent.RetryPreview)
        advanceUntilIdle()

        assertTrue(viewModel.previewState.value is ReportPreviewUiState.Found)
    }

    @Test
    fun dataThatNoLongerExists_hasNoPreview() = runTest {
        val stored = environment.generatedReports.add(details())
        val expected = ReportPreviewUiState.PreviewUnavailable(stored.toItem())

        reportRepository.result = ReportResult.NoData
        assertEquals(expected, restoredPreview(stored).previewState.value)

        reportRepository.result = ReportResult.Failed(ReportError.NOT_FOUND)
        assertEquals(expected, restoredPreview(stored).previewState.value)
    }

    @Test
    fun removedFormat_showsThatItIsUnavailableWithoutLoading() = runTest {
        val stored = environment.generatedReports.add(details(formatId = "removed"))

        assertEquals(ReportPreviewUiState.FormatUnavailable(stored.toItem()), restoredPreview(stored).previewState.value)
        assertTrue(reportRepository.filters.isEmpty())
    }

    @Test
    fun olderFileWithoutFilterDetails_hasNoPreview() = runTest {
        val stored = environment.generatedReports.add(details(formatId = null, merchantId = null))

        assertEquals(ReportPreviewUiState.PreviewUnavailable(stored.toItem()), restoredPreview(stored).previewState.value)
        assertTrue(reportRepository.filters.isEmpty())
    }

    @Test
    fun missingReport_isNotFound() = runTest {
        val viewModel = environment.openedViewModel(this)

        viewModel.onEvent(ReportsEvent.PreviewOpened("missing"))
        advanceUntilIdle()

        assertEquals(ReportPreviewUiState.NotFound, viewModel.previewState.value)
    }
}
