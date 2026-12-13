package com.example.paypulse.ui.reports

import com.example.paypulse.MainDispatcherRule
import com.example.paypulse.domain.report.ReportError
import com.example.paypulse.domain.report.ReportResult
import com.example.paypulse.domain.report.ReportSaveResult
import com.example.paypulse.ui.reports.ReportsTestEnvironment.Companion.details
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ReportsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val environment = ReportsTestEnvironment()
    private val generatedReports = environment.generatedReports

    @Test
    fun generating_savesTheFileWithEverythingNeededToReloadIt() = runTest {
        val viewModel = environment.openedViewModel(this)
        environment.generate(this, viewModel, outletId = 2)

        val expected = details(outletIds = setOf(2)).copy(outletName = "Prodajno mjesto 2")
        assertEquals(expected, generatedReports.stored.single().details)
        assertTrue(generatedReports.savedBytes.single().isNotEmpty())
        assertEquals(ReportGeneration.Idle, viewModel.uiState.value.generation)
    }

    @Test
    fun generating_showsTheNewReportAtTheTopOfTheList() = runTest {
        val older = generatedReports.add(details())
        val viewModel = environment.openedViewModel(this)

        environment.generate(this, viewModel)

        assertEquals(listOf("stored-2", older.id), viewModel.uiState.value.reports.map { it.id })
    }

    @Test
    fun noData_isShownAndNoFileIsSaved() = runTest {
        environment.reportRepository.result = ReportResult.NoData
        val viewModel = environment.openedViewModel(this)
        environment.generate(this, viewModel)

        assertEquals(ReportGeneration.NoData, viewModel.uiState.value.generation)
        assertTrue(generatedReports.stored.isEmpty())
    }

    @Test
    fun failedLoading_isShownAndNoFileIsSaved() = runTest {
        environment.reportRepository.result = ReportResult.Failed(ReportError.NETWORK)
        val viewModel = environment.openedViewModel(this)
        environment.generate(this, viewModel)

        assertEquals(ReportGeneration.Failed, viewModel.uiState.value.generation)
        assertTrue(generatedReports.stored.isEmpty())
    }

    @Test
    fun fullStorage_showsTheErrorAndRetrySavesTheReport() = runTest {
        generatedReports.saveFailure = IOException("disk full")
        val viewModel = environment.openedViewModel(this)
        environment.generate(this, viewModel)
        assertEquals(ReportGeneration.Failed, viewModel.uiState.value.generation)

        generatedReports.saveFailure = null
        viewModel.onEvent(ReportsEvent.RetryGenerate)
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.reports.size)
        assertEquals(ReportGeneration.Idle, viewModel.uiState.value.generation)
    }

    @Test
    fun opening_showsTheReportsSavedBeforeTheRestartNewestFirst() = runTest {
        val older = generatedReports.add(details())
        val newer = generatedReports.add(details())

        val afterRestart = environment.openedViewModel(this)

        assertEquals(listOf(newer.toItem(), older.toItem()), afterRestart.uiState.value.reports)
    }

    @Test
    fun save_showsTheNameOfTheFileInDownloadsUntilTheMessageIsShown() = runTest {
        val report = generatedReports.add(details())
        environment.downloads.result = ReportSaveResult.Saved("report (1).txt")
        val viewModel = environment.openedViewModel(this)

        viewModel.onEvent(ReportsEvent.SaveClicked(report.id))
        advanceUntilIdle()
        assertEquals(listOf(report), environment.downloads.saved)
        assertEquals(ReportMessage.Saved("report (1).txt"), viewModel.uiState.value.message)

        viewModel.onEvent(ReportsEvent.MessageShown)
        assertNull(viewModel.uiState.value.message)
    }

    @Test
    fun failedSave_showsTheError() = runTest {
        val report = generatedReports.add(details())
        environment.downloads.result = ReportSaveResult.Failed
        val viewModel = environment.openedViewModel(this)

        viewModel.onEvent(ReportsEvent.SaveClicked(report.id))
        advanceUntilIdle()

        assertEquals(ReportMessage.SaveFailed, viewModel.uiState.value.message)
    }

    @Test
    fun savingAMissingReport_showsTheErrorWithoutWriting() = runTest {
        val viewModel = environment.openedViewModel(this)

        viewModel.onEvent(ReportsEvent.SaveClicked("missing"))
        advanceUntilIdle()

        assertEquals(ReportMessage.SaveFailed, viewModel.uiState.value.message)
        assertTrue(environment.downloads.saved.isEmpty())
    }

    @Test
    fun savingToDownloads_isOfferedOnlyWhenThePhoneSupportsIt() = runTest {
        assertTrue(environment.openedViewModel(this).uiState.value.canSaveToDownloads)

        environment.downloads = StubReportDownloads(isAvailable = false)

        assertFalse(environment.openedViewModel(this).uiState.value.canSaveToDownloads)
    }

    @Test
    fun share_offersTheReportOnceToTheShareSheet() = runTest {
        val report = generatedReports.add(details())
        val viewModel = environment.openedViewModel(this)

        viewModel.onEvent(ReportsEvent.ShareClicked(report.id))
        advanceUntilIdle()
        assertEquals(report, viewModel.uiState.value.reportToShare)

        viewModel.onEvent(ReportsEvent.ShareFinished(opened = true))
        assertNull(viewModel.uiState.value.reportToShare)
        assertNull(viewModel.uiState.value.message)
    }

    @Test
    fun shareSheetThatCannotOpen_showsTheError() = runTest {
        val report = generatedReports.add(details())
        val viewModel = environment.openedViewModel(this)
        viewModel.onEvent(ReportsEvent.ShareClicked(report.id))
        advanceUntilIdle()

        viewModel.onEvent(ReportsEvent.ShareFinished(opened = false))

        assertNull(viewModel.uiState.value.reportToShare)
        assertEquals(ReportMessage.ShareFailed, viewModel.uiState.value.message)
    }

    @Test
    fun sharingAMissingReport_showsTheError() = runTest {
        val viewModel = environment.openedViewModel(this)

        viewModel.onEvent(ReportsEvent.ShareClicked("missing"))
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.reportToShare)
        assertEquals(ReportMessage.ShareFailed, viewModel.uiState.value.message)
    }
}
