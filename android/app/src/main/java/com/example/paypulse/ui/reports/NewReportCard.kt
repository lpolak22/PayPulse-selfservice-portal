package com.example.paypulse.ui.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.paypulse.R
import com.example.paypulse.domain.report.ReportPeriodType
import com.example.paypulse.ui.components.LoadingButton
import com.example.paypulse.ui.components.SegmentedSwitch

@Composable
fun NewReportCard(state: ReportsUiState, onEvent: (ReportsEvent) -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = stringResource(R.string.reports_new_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() }
            )
            MerchantField(state = state, onEvent = onEvent)
            ReportFilters(state = state, onEvent = onEvent)
            OutletField(state = state, onEvent = onEvent)
            ReportFormatChips(
                formats = state.formats,
                selectedId = state.selectedFormatId,
                onSelect = { onEvent(ReportsEvent.FormatSelected(it)) }
            )
            GenerateSection(state = state, onEvent = onEvent)
        }
    }
}

@Composable
private fun ReportFilters(state: ReportsUiState, onEvent: (ReportsEvent) -> Unit) {
    SegmentedSwitch(
        options = ReportPeriodType.entries,
        selected = state.type,
        onSelect = { onEvent(ReportsEvent.TypeSelected(it)) },
        label = { stringResource(it.label()) }
    )
    ReportPeriodField(
        type = state.type,
        period = state.period,
        today = state.today,
        onDateSelected = { onEvent(ReportsEvent.PeriodDateSelected(it)) }
    )
}

@Composable
private fun GenerateSection(state: ReportsUiState, onEvent: (ReportsEvent) -> Unit) {
    LoadingButton(
        text = stringResource(R.string.reports_generate),
        loadingDescription = stringResource(R.string.reports_generating),
        isLoading = state.isGenerating,
        onClick = { onEvent(ReportsEvent.GenerateClicked) },
        enabled = state.canGenerate,
        modifier = Modifier.fillMaxWidth()
    )
    GenerationMessage(generation = state.generation, onRetry = { onEvent(ReportsEvent.RetryGenerate) })
}
