package com.example.paypulse.ui.reports

import android.content.ActivityNotFoundException
import android.content.Context
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.paypulse.R
import com.example.paypulse.data.AppContainer
import com.example.paypulse.data.report.ReportSharer
import com.example.paypulse.domain.report.StoredReport

@Composable
fun ReportFileEffects(
    state: ReportsUiState,
    snackbarHostState: SnackbarHostState,
    onEvent: (ReportsEvent) -> Unit,
    sharer: ReportSharer = AppContainer.reportSharer
) {
    val context = LocalContext.current
    val messageText = state.message?.text()
    LaunchedEffect(messageText) {
        if (messageText != null) {
            snackbarHostState.showSnackbar(messageText)
            onEvent(ReportsEvent.MessageShown)
        }
    }
    LaunchedEffect(state.reportToShare) {
        state.reportToShare?.let { onEvent(ReportsEvent.ShareFinished(opened = context.openShareSheet(sharer, it))) }
    }
}

@Composable
private fun ReportMessage.text(): String = when (this) {
    is ReportMessage.Saved -> stringResource(R.string.report_saved_to_downloads, fileName)
    ReportMessage.SaveFailed -> stringResource(R.string.report_save_failed)
    ReportMessage.ShareFailed -> stringResource(R.string.reports_share_failed)
}

private fun Context.openShareSheet(sharer: ReportSharer, report: StoredReport): Boolean {
    val intent = sharer.shareIntent(report) ?: return false
    return try {
        startActivity(intent)
        true
    } catch (error: ActivityNotFoundException) {
        false
    }
}
