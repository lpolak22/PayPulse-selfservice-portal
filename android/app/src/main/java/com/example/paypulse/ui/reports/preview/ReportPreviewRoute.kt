package com.example.paypulse.ui.reports.preview

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.paypulse.ui.reports.ReportFileEffects
import com.example.paypulse.ui.reports.ReportsEvent
import com.example.paypulse.ui.reports.ReportsViewModel

@Composable
fun ReportPreviewRoute(
    reportId: String,
    reportsViewModel: ReportsViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewState by reportsViewModel.previewState.collectAsStateWithLifecycle()
    val reportsState by reportsViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(reportId, reportsViewModel) { reportsViewModel.onEvent(ReportsEvent.PreviewOpened(reportId)) }
    ReportFileEffects(state = reportsState, snackbarHostState = snackbarHostState, onEvent = reportsViewModel::onEvent)
    ReportPreviewScreen(
        state = previewState,
        canSaveToDownloads = reportsState.canSaveToDownloads,
        onEvent = reportsViewModel::onEvent,
        onBackClick = onBackClick,
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    )
}
