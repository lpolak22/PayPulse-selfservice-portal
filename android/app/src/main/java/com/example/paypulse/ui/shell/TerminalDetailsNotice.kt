package com.example.paypulse.ui.shell

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.paypulse.R

@Composable
internal fun rememberTerminalDetailsNotice(): (Long) -> Unit {
    val context = LocalContext.current
    val message = stringResource(R.string.terminal_details_coming_soon)
    return remember(context, message) {
        { _: Long -> Toast.makeText(context, message, Toast.LENGTH_SHORT).show() }
    }
}
