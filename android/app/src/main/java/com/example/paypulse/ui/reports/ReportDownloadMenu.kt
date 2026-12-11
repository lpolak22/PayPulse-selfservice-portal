package com.example.paypulse.ui.reports

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.paypulse.R

@Composable
fun ReportDownloadMenu(
    report: GeneratedReportItem,
    canSaveToDownloads: Boolean,
    onEvent: (ReportsEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val select: (ReportsEvent) -> Unit = { event ->
        expanded = false
        onEvent(event)
    }
    Box(modifier = modifier) {
        IconButton(onClick = { expanded = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_download),
                contentDescription = stringResource(R.string.reports_download, typeAndPeriodText(report))
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (canSaveToDownloads) {
                DownloadOption(text = stringResource(R.string.reports_save_to_downloads)) {
                    select(ReportsEvent.SaveClicked(report.id))
                }
            }
            DownloadOption(text = stringResource(R.string.reports_share)) { select(ReportsEvent.ShareClicked(report.id)) }
        }
    }
}

@Composable
private fun DownloadOption(text: String, onClick: () -> Unit) {
    DropdownMenuItem(text = { Text(text = text) }, onClick = onClick, modifier = Modifier.heightIn(min = 48.dp))
}
