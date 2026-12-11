package com.example.paypulse.ui.reports.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.paypulse.R
import com.example.paypulse.ui.components.BackTopBar
import com.example.paypulse.ui.components.LoadingScreen
import com.example.paypulse.ui.reports.GeneratedReportItem
import com.example.paypulse.ui.reports.ReportDownloadMenu
import com.example.paypulse.ui.reports.ReportsEvent
import com.example.paypulse.ui.reports.outletText
import com.example.paypulse.ui.reports.typeAndPeriodText

@Composable
fun ReportPreviewScreen(
    state: ReportPreviewUiState,
    canSaveToDownloads: Boolean,
    onEvent: (ReportsEvent) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHost: @Composable () -> Unit = {}
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            BackTopBar(
                title = stringResource(R.string.reports_preview_title),
                backDescription = stringResource(R.string.reports_preview_back),
                onBackClick = onBackClick
            )
        },
        snackbarHost = snackbarHost,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(padding)
        when (state) {
            ReportPreviewUiState.Loading -> LoadingScreen(modifier = contentModifier)
            ReportPreviewUiState.NotFound -> PreviewNotFoundMessage(modifier = contentModifier.padding(16.dp))
            is ReportPreviewUiState.Available -> AvailableContent(state, canSaveToDownloads, onEvent, contentModifier)
        }
    }
}

@Composable
private fun AvailableContent(
    state: ReportPreviewUiState.Available,
    canSaveToDownloads: Boolean,
    onEvent: (ReportsEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ReportSummary(item = state.item, modifier = Modifier.weight(1f))
            ReportDownloadMenu(report = state.item, canSaveToDownloads = canSaveToDownloads, onEvent = onEvent)
        }
        PreviewContent(
            state = state,
            onRetry = { onEvent(ReportsEvent.RetryPreview) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}

@Composable
private fun PreviewContent(state: ReportPreviewUiState.Available, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val messageModifier = modifier.verticalScroll(rememberScrollState())
    when (state) {
        is ReportPreviewUiState.Found -> state.format.Preview(report = state.report, modifier = modifier)
        is ReportPreviewUiState.FormatUnavailable -> FormatUnavailableMessage(state.item.formatLabel, messageModifier)
        is ReportPreviewUiState.PreviewUnavailable -> PreviewUnavailableMessage(messageModifier)
        is ReportPreviewUiState.Failed -> PreviewFailedMessage(onRetry = onRetry, modifier = messageModifier)
    }
}

@Composable
private fun ReportSummary(item: GeneratedReportItem, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = typeAndPeriodText(item),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = stringResource(R.string.reports_row_merchant_outlet, item.merchantName, outletText(item.outletName)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(R.string.reports_preview_format, item.formatLabel),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
