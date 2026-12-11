package com.example.paypulse.ui.users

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
fun UsersLoadError(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    StatusMessage(
        icon = R.drawable.ic_error_outline,
        title = stringResource(R.string.users_error_load_title),
        body = stringResource(R.string.users_error_load_body),
        modifier = modifier
    ) {
        Button(onClick = onRetry, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(text = stringResource(R.string.users_retry))
        }
    }
}
