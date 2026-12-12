package com.example.paypulse.ui.outlets.details

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.paypulse.R
import com.example.paypulse.domain.outlet.OutletDetails
import com.example.paypulse.domain.outlet.OutletError
import com.example.paypulse.ui.components.BackTopBar
import com.example.paypulse.ui.components.Breadcrumb
import com.example.paypulse.ui.components.BreadcrumbItem
import com.example.paypulse.ui.components.StatusMessage
import com.example.paypulse.ui.outlets.body
import com.example.paypulse.ui.outlets.icon
import com.example.paypulse.ui.outlets.title

@Composable
fun OutletDetailsScreen(
    state: OutletDetailsUiState,
    onEvent: (OutletDetailsEvent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHost: @Composable () -> Unit = {}
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            BackTopBar(
                title = stringResource(R.string.outlet_details_title),
                backDescription = stringResource(R.string.outlet_details_back),
                onBackClick = { onEvent(OutletDetailsEvent.BackClicked) }
            )
        },
        snackbarHost = snackbarHost,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutletBreadcrumb(details = (state as? OutletDetailsUiState.Loaded)?.details, onEvent = onEvent)
            Box(modifier = Modifier.weight(1f)) { OutletDetailsBody(state = state, onEvent = onEvent) }
        }
    }
}

@Composable
private fun OutletDetailsBody(state: OutletDetailsUiState, onEvent: (OutletDetailsEvent) -> Unit) {
    when (state) {
        OutletDetailsUiState.Loading -> OutletDetailsSkeleton()
        OutletDetailsUiState.NotFound -> NotFoundMessage(onEvent = onEvent)
        is OutletDetailsUiState.Error -> ErrorMessage(error = state.error, onEvent = onEvent)
        is OutletDetailsUiState.Loaded -> OutletDetailsContent(details = state.details, onEvent = onEvent)
    }
}

@Composable
private fun OutletBreadcrumb(details: OutletDetails?, onEvent: (OutletDetailsEvent) -> Unit) {
    Breadcrumb(
        items = listOfNotNull(
            BreadcrumbItem(stringResource(R.string.merchants_title)) { onEvent(OutletDetailsEvent.MerchantsClicked) },
            details?.let { BreadcrumbItem(it.merchant.name) { onEvent(OutletDetailsEvent.MerchantClicked(it.merchant.id)) } },
            details?.let { BreadcrumbItem(it.name) }
        ),
        modifier = Modifier.padding(horizontal = 12.dp)
    )
}

@Composable
private fun NotFoundMessage(onEvent: (OutletDetailsEvent) -> Unit) {
    StatusMessage(
        icon = R.drawable.ic_store,
        title = stringResource(R.string.outlet_details_not_found_title),
        body = stringResource(R.string.outlet_details_not_found_body),
        modifier = Modifier.verticalScroll(rememberScrollState())
    ) {
        MessageButton(text = stringResource(R.string.outlet_details_back)) { onEvent(OutletDetailsEvent.BackClicked) }
    }
}

@Composable
private fun ErrorMessage(error: OutletError, onEvent: (OutletDetailsEvent) -> Unit) {
    StatusMessage(
        icon = error.icon(),
        title = stringResource(error.title()),
        body = stringResource(error.body()),
        modifier = Modifier.verticalScroll(rememberScrollState())
    ) {
        MessageButton(text = stringResource(R.string.outlets_retry)) { onEvent(OutletDetailsEvent.Retry) }
    }
}

@Composable
private fun MessageButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.heightIn(min = 48.dp)) {
        Text(text = text)
    }
}
