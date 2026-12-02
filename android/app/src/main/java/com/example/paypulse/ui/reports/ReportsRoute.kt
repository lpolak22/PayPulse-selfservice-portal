package com.example.paypulse.ui.reports

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ReportsRoute(
    onMenuClick: () -> Unit,
    onReportClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReportsViewModel = viewModel(factory = ReportsViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnMenuClick by rememberUpdatedState(onMenuClick)
    val currentOnReportClick by rememberUpdatedState(onReportClick)
    val onEvent: (ReportsEvent) -> Unit = remember(viewModel) {
        { event ->
            when (event) {
                ReportsEvent.MenuClicked -> currentOnMenuClick()
                is ReportsEvent.ReportClicked -> currentOnReportClick(event.id)
                else -> viewModel.onEvent(event)
            }
        }
    }
    ReportsScreen(state = state, onEvent = onEvent, modifier = modifier)
}
