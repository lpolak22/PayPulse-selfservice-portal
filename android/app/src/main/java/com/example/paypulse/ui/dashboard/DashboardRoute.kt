package com.example.paypulse.ui.dashboard

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.paypulse.ui.dashboard.charts.DashboardChartCallbacks

@Composable
fun DashboardRoute(
    firstName: String,
    onMenuClick: () -> Unit,
    onShowAllTransactions: () -> Unit,
    onTransactionClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    viewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnMenuClick by rememberUpdatedState(onMenuClick)
    val currentOnShowAll by rememberUpdatedState(onShowAllTransactions)
    val currentOnTransactionClick by rememberUpdatedState(onTransactionClick)
    val actions = remember(viewModel) {
        DashboardActions(
            onMenuClick = { currentOnMenuClick() },
            onPeriodSelected = viewModel::onPeriodSelected,
            onRetry = viewModel::onRetry,
            onRefresh = viewModel::onRefresh,
            onShowAllTransactions = { currentOnShowAll() },
            onTransactionClick = { id -> currentOnTransactionClick(id) },
            charts = DashboardChartCallbacks(viewModel::onTrendSelected, viewModel::onBrandSelected, viewModel::onAcquirerSelected)
        )
    }
    DashboardScreen(
        state = state,
        firstName = firstName,
        actions = actions,
        modifier = modifier,
        scrollState = scrollState
    )
}
