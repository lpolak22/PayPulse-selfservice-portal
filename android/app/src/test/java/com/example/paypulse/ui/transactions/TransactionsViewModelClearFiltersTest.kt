package com.example.paypulse.ui.transactions

import androidx.lifecycle.SavedStateHandle
import com.example.paypulse.MainDispatcherRule
import com.example.paypulse.domain.transaction.OutletFilter
import com.example.paypulse.domain.transaction.TransactionSort
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionsViewModelClearFiltersTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = StubTransactionRepository()
    private val clock = Clock.fixed(Instant.parse("2026-12-11T10:00:00Z"), ZoneOffset.UTC)

    private fun TestScope.openedViewModel(initialOutlet: OutletFilter? = null): TransactionsViewModel =
        TransactionsViewModel(repository, clock, SavedStateHandle(), initialOutlet).also { advanceUntilIdle() }

    @Test
    fun defaultFilters_cannotBeCleared() = runTest {
        val state = openedViewModel().uiState.value

        assertEquals(TransactionsContent.Empty, state.content)
        assertFalse(state.canClearFilters)
    }

    @Test
    fun outletFilter_canBeCleared() = runTest {
        assertTrue(openedViewModel(OutletFilter(id = 11, name = "PM Ilica 12")).uiState.value.canClearFilters)
    }

    @Test
    fun searchedCode_canBeCleared() = runTest {
        val viewModel = openedViewModel()

        viewModel.onEvent(TransactionsEvent.SearchChanged("A1B2C3"))
        viewModel.onEvent(TransactionsEvent.SearchSubmitted)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.canClearFilters)
    }

    @Test
    fun appliedOption_canBeClearedAndClearingReturnsToTheDefaults() = runTest {
        val viewModel = openedViewModel()
        viewModel.onEvent(TransactionsEvent.FilterButtonClicked)
        viewModel.onEvent(FilterSheetEvent.OptionToggled(statusOptions.first()))
        viewModel.onEvent(FilterSheetEvent.Apply)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.canClearFilters)

        viewModel.onEvent(TransactionsEvent.ClearFilters)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.canClearFilters)
    }

    @Test
    fun changedSortOnly_cannotBeCleared() = runTest {
        val viewModel = openedViewModel()

        viewModel.onEvent(TransactionsEvent.FilterButtonClicked)
        viewModel.onEvent(FilterSheetEvent.SortChanged(TransactionSort.HIGHEST_AMOUNT_FIRST))
        viewModel.onEvent(FilterSheetEvent.Apply)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.canClearFilters)
    }
}
