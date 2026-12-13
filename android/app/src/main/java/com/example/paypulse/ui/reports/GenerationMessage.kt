package com.example.paypulse.ui.reports

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.example.paypulse.R
import com.example.paypulse.ui.components.MessageBanner

@Composable
fun GenerationMessage(generation: ReportGeneration, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    when (generation) {
        ReportGeneration.NoData -> NoDataNote(modifier = modifier)
        ReportGeneration.Failed -> MessageBanner(
            message = stringResource(R.string.reports_error),
            actionLabel = stringResource(R.string.reports_retry),
            onAction = onRetry,
            modifier = modifier
        )
        ReportGeneration.Idle, ReportGeneration.Generating -> Unit
    }
}

@Composable
private fun NoDataNote(modifier: Modifier = Modifier) {
    ReportInfoNote(
        text = stringResource(R.string.reports_no_data),
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite }
    )
}
