package com.example.paypulse.ui.reports.preview

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.paypulse.R
import com.example.paypulse.ui.components.StatusMessage

@Composable
internal fun PreviewNotFoundMessage(modifier: Modifier = Modifier) {
    StatusMessage(
        icon = R.drawable.ic_description,
        title = stringResource(R.string.reports_preview_not_found_title),
        body = stringResource(R.string.reports_preview_not_found_body),
        modifier = modifier
    )
}

@Composable
internal fun FormatUnavailableMessage(formatLabel: String, modifier: Modifier = Modifier) {
    StatusMessage(
        icon = R.drawable.ic_description,
        title = stringResource(R.string.reports_preview_format_unavailable_title, formatLabel),
        body = stringResource(R.string.reports_preview_unavailable_body),
        modifier = modifier
    )
}

@Composable
internal fun PreviewUnavailableMessage(modifier: Modifier = Modifier) {
    StatusMessage(
        icon = R.drawable.ic_description,
        title = stringResource(R.string.reports_preview_unavailable_title),
        body = stringResource(R.string.reports_preview_unavailable_body),
        modifier = modifier
    )
}

@Composable
internal fun PreviewFailedMessage(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    StatusMessage(
        icon = R.drawable.ic_cloud_off,
        title = stringResource(R.string.reports_preview_failed_title),
        body = stringResource(R.string.reports_preview_failed_body),
        modifier = modifier
    ) {
        Button(onClick = onRetry, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(text = stringResource(R.string.reports_retry))
        }
    }
}
