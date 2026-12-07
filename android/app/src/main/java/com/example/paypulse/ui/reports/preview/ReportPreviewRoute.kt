package com.example.paypulse.ui.reports.preview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.paypulse.ui.reports.ReportsViewModel

@Composable
fun ReportPreviewRoute(
    reportId: String,
    reportsViewModel: ReportsViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state = remember(reportId, reportsViewModel) { reportsViewModel.previewState(reportId) }
    ReportPreviewScreen(state = state, onBackClick = onBackClick, modifier = modifier)
}
