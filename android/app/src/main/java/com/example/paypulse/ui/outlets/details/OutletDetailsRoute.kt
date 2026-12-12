package com.example.paypulse.ui.outlets.details

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

class OutletDetailsNavigation(
    val onBackClick: () -> Unit,
    val onMerchantsClick: () -> Unit,
    val onMerchantClick: (Long) -> Unit,
    val onTerminalClick: (Long) -> Unit,
    val onTransactionsClick: (Long, String) -> Unit
)

@Composable
fun OutletDetailsRoute(
    outletId: Long,
    navigation: OutletDetailsNavigation,
    modifier: Modifier = Modifier,
    viewModel: OutletDetailsViewModel = viewModel(factory = OutletDetailsViewModel.factory(outletId))
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentNavigation by rememberUpdatedState(navigation)
    val snackbarHostState = remember { SnackbarHostState() }
    val openContact = rememberContactLauncher(snackbarHostState)
    val onEvent: (OutletDetailsEvent) -> Unit = remember(viewModel, openContact) {
        { event ->
            when (event) {
                OutletDetailsEvent.BackClicked -> currentNavigation.onBackClick()
                OutletDetailsEvent.MerchantsClicked -> currentNavigation.onMerchantsClick()
                is OutletDetailsEvent.MerchantClicked -> currentNavigation.onMerchantClick(event.id)
                is OutletDetailsEvent.TerminalClicked -> currentNavigation.onTerminalClick(event.id)
                is OutletDetailsEvent.TransactionsClicked -> currentNavigation.onTransactionsClick(event.id, event.name)
                is OutletDetailsEvent.ContactClicked -> openContact(event.link)
                OutletDetailsEvent.Retry -> viewModel.onRetry()
            }
        }
    }
    OutletDetailsScreen(state = state, onEvent = onEvent, modifier = modifier) { SnackbarHost(snackbarHostState) }
}
