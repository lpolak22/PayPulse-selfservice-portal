package com.example.paypulse.ui.outlets.details

import android.net.Uri
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import com.example.paypulse.R
import kotlinx.coroutines.launch

sealed interface ContactLink {
    data class Phone(val number: String) : ContactLink
    data class Email(val address: String) : ContactLink
}

@Composable
fun rememberContactLauncher(snackbarHostState: SnackbarHostState): (ContactLink) -> Unit {
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val noAppMessage = stringResource(R.string.outlet_details_no_contact_app)
    return remember(uriHandler, scope, snackbarHostState, noAppMessage) {
        { link ->
            try {
                uriHandler.openUri(link.toUri())
            } catch (exception: IllegalArgumentException) {
                scope.launch { snackbarHostState.showSnackbar(noAppMessage) }
            }
        }
    }
}

private fun ContactLink.toUri(): String = when (this) {
    is ContactLink.Phone -> Uri.fromParts("tel", number, null)
    is ContactLink.Email -> Uri.fromParts("mailto", address, null)
}.toString()
