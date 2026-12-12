package com.example.paypulse.ui.outlets.details

import com.example.paypulse.MainDispatcherRule
import com.example.paypulse.domain.outlet.OutletDetailsResult
import com.example.paypulse.domain.outlet.OutletError
import com.example.paypulse.ui.outlets.StubOutletRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

private const val OUTLET_ID = 11L

@OptIn(ExperimentalCoroutinesApi::class)
class OutletDetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = StubOutletRepository().apply {
        defaultDetailsResult = OutletDetailsResult.Success(outletDetails())
    }

    private fun TestScope.openedViewModel(): OutletDetailsViewModel =
        OutletDetailsViewModel(OUTLET_ID, repository).also { advanceUntilIdle() }

    @Test
    fun opening_showsLoadingThenTheOutletFromTheRoute() = runTest {
        val viewModel = OutletDetailsViewModel(OUTLET_ID, repository)
        assertEquals(OutletDetailsUiState.Loading, viewModel.uiState.value)
        advanceUntilIdle()

        assertEquals(OutletDetailsUiState.Loaded(outletDetails()), viewModel.uiState.value)
        assertEquals(listOf(OUTLET_ID), repository.detailsRequests)
    }

    @Test
    fun outletWithoutTerminals_showsLoadedWithEmptyTerminals() = runTest {
        repository.defaultDetailsResult = OutletDetailsResult.Success(outletDetails(terminals = emptyList()))
        val state = openedViewModel().uiState.value as OutletDetailsUiState.Loaded

        assertEquals(emptyList<Any>(), state.details.terminals)
    }

    @Test
    fun outletOfAnotherOrganisation_showsNotFound() = runTest {
        repository.defaultDetailsResult = OutletDetailsResult.Failure(OutletError.OUTLET_NOT_FOUND)

        assertEquals(OutletDetailsUiState.NotFound, openedViewModel().uiState.value)
    }

    @Test
    fun retryAfterNetworkError_loadsAgain() = runTest {
        repository.enqueueDetails(OutletDetailsResult.Failure(OutletError.NETWORK))
        val viewModel = openedViewModel()
        assertEquals(OutletDetailsUiState.Error(OutletError.NETWORK), viewModel.uiState.value)

        viewModel.onRetry()
        advanceUntilIdle()

        assertEquals(OutletDetailsUiState.Loaded(outletDetails()), viewModel.uiState.value)
        assertEquals(listOf(OUTLET_ID, OUTLET_ID), repository.detailsRequests)
    }
}
