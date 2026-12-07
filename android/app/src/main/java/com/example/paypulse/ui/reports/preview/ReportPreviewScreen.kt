package com.example.paypulse.ui.reports.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.paypulse.R
import com.example.paypulse.ui.components.BackTopBar
import com.example.paypulse.ui.components.StatusMessage
import com.example.paypulse.ui.reports.GeneratedReportItem
import com.example.paypulse.ui.reports.label
import com.example.paypulse.ui.reports.outletText
import com.example.paypulse.ui.reports.periodText

@Composable
fun ReportPreviewScreen(state: ReportPreviewUiState, onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            BackTopBar(
                title = stringResource(R.string.reports_preview_title),
                backDescription = stringResource(R.string.reports_preview_back),
                onBackClick = onBackClick
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(padding)
        when (state) {
            is ReportPreviewUiState.Found -> FoundContent(state = state, modifier = contentModifier)
            ReportPreviewUiState.NotFound -> NotFoundContent(modifier = contentModifier)
        }
    }
}

@Composable
private fun FoundContent(state: ReportPreviewUiState.Found, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ReportSummary(item = state.item)
        state.format.Preview(
            report = state.report,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}

@Composable
private fun ReportSummary(item: GeneratedReportItem) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = stringResource(R.string.reports_row_type_period, stringResource(item.type.label()), periodText(item.type, item.period)),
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

@Composable
private fun NotFoundContent(modifier: Modifier = Modifier) {
    StatusMessage(
        icon = R.drawable.ic_description,
        title = stringResource(R.string.reports_preview_not_found_title),
        body = stringResource(R.string.reports_preview_not_found_body),
        modifier = modifier.padding(16.dp)
    )
}
