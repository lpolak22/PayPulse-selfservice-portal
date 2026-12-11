package com.example.paypulse.ui.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.paypulse.R
import com.example.paypulse.ui.components.PayPulseTopBar
import com.example.paypulse.ui.components.StatusMessage

@Composable
fun ReportsScreen(
    state: ReportsUiState,
    onEvent: (ReportsEvent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHost: @Composable () -> Unit = {}
) {
    Scaffold(
        modifier = modifier,
        topBar = { PayPulseTopBar(onMenuClick = { onEvent(ReportsEvent.MenuClicked) }) },
        snackbarHost = snackbarHost,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        ReportsContent(
            state = state,
            onEvent = onEvent,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        )
    }
}

@Composable
private fun ReportsContent(state: ReportsUiState, onEvent: (ReportsEvent) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Heading(text = stringResource(R.string.reports_title), style = MaterialTheme.typography.headlineMedium) }
        item { NewReportCard(state = state, onEvent = onEvent) }
        item {
            Heading(
                text = stringResource(R.string.reports_generated_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        generatedReports(state = state, onEvent = onEvent)
    }
}

private fun LazyListScope.generatedReports(state: ReportsUiState, onEvent: (ReportsEvent) -> Unit) {
    if (state.reports.isEmpty()) {
        item { EmptyReports() }
        return
    }
    items(state.reports, key = { it.id }) { report ->
        GeneratedReportRow(report = report, canSaveToDownloads = state.canSaveToDownloads, onEvent = onEvent)
    }
}

@Composable
private fun Heading(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = style,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier.semantics { heading() }
    )
}

@Composable
private fun EmptyReports() {
    StatusMessage(
        icon = R.drawable.ic_inbox,
        title = stringResource(R.string.reports_generated_empty_title),
        body = stringResource(R.string.reports_generated_empty_body)
    )
}
