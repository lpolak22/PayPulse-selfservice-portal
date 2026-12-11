package com.example.paypulse.ui.transactions

import androidx.lifecycle.SavedStateHandle
import com.example.paypulse.MainDispatcherRule
import com.example.paypulse.domain.transaction.OutletFilter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionsViewModelOutletTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = StubTransactionRepository()
    private val clock = Clock.fixed(Instant.parse("2026-12-11T10:00:00Z"), ZoneOffset.UTC)
    private val ilica = OutletFilter(id = 11, name = "PM Ilica 12")

    private fun TestScope.openedViewModel(
        initialOutlet: OutletFilter? = ilica,
        savedStateHandle: SavedStateHandle = SavedStateHandle()
    ): TransactionsViewModel =
        TransactionsViewModel(repository, clock, savedStateHandle, initialOutlet).also { advanceUntilIdle() }

    @Test
    fun openingForAnOutlet_loadsOnlyItsTransactionsAndShowsTheChip() = runTest {
        val viewModel = openedViewModel()

        assertEquals(ilica, repository.queries.single().filters.outlet)
        assertEquals(listOf(ActiveFilter.Outlet(ilica)), viewModel.uiState.value.activeFilters)
    }

    @Test
    fun openingWithoutAnOutlet_loadsAllTransactions() = runTest {
        val viewModel = openedViewModel(initialOutlet = null)

        assertNull(repository.queries.single().filters.outlet)
        assertEquals(emptyList<ActiveFilter>(), viewModel.uiState.value.activeFilters)
    }

    @Test
    fun removingTheOutletChip_loadsAllTransactions() = runTest {
        val viewModel = openedViewModel()

        viewModel.onEvent(TransactionsEvent.ActiveFilterRemoved(ActiveFilter.Outlet(ilica)))
        advanceUntilIdle()

        assertNull(repository.queries.last().filters.outlet)
        assertEquals(emptyList<ActiveFilter>(), viewModel.uiState.value.activeFilters)
    }

    @Test
    fun clearingFilters_removesTheOutletToo() = runTest {
        val viewModel = openedViewModel()

        viewModel.onEvent(TransactionsEvent.ClearFilters)
        advanceUntilIdle()

        assertNull(repository.queries.last().filters.outlet)
    }

    @Test
    fun applyingOtherFilters_keepsTheOutlet() = runTest {
        val viewModel = openedViewModel()

        viewModel.onEvent(TransactionsEvent.FilterButtonClicked)
        viewModel.onEvent(FilterSheetEvent.OptionToggled(statusOptions.first()))
        viewModel.onEvent(FilterSheetEvent.Apply)
        advanceUntilIdle()

        assertEquals(ilica, repository.queries.last().filters.outlet)
        assertEquals(ActiveFilter.Outlet(ilica), viewModel.uiState.value.activeFilters.first())
    }

    @Test
    fun outletFilter_isSavedWithTheOtherFilters() = runTest {
        val savedState = SavedStateHandle()
        openedViewModel(savedStateHandle = savedState).run {
            onEvent(TransactionsEvent.FilterButtonClicked)
            onEvent(FilterSheetEvent.OptionToggled(statusOptions.first()))
            onEvent(FilterSheetEvent.Apply)
        }
        advanceUntilIdle()

        val recreated = openedViewModel(initialOutlet = null, savedStateHandle = savedState)

        assertEquals(ilica, recreated.uiState.value.filters.outlet)
        assertEquals(ilica, repository.queries.last().filters.outlet)
    }

    @Test
    fun removedOutletChip_staysRemovedAfterTheScreenIsRecreated() = runTest {
        val savedState = SavedStateHandle()
        openedViewModel(savedStateHandle = savedState)
            .onEvent(TransactionsEvent.ActiveFilterRemoved(ActiveFilter.Outlet(ilica)))
        advanceUntilIdle()

        val recreated = openedViewModel(savedStateHandle = savedState)

        assertNull(recreated.uiState.value.filters.outlet)
        assertNull(repository.queries.last().filters.outlet)
    }
}
