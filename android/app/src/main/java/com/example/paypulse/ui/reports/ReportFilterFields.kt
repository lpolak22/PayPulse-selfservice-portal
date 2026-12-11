package com.example.paypulse.ui.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.paypulse.R
import com.example.paypulse.ui.components.MessageBanner
import com.example.paypulse.ui.components.SelectField

@Composable
fun MerchantField(state: ReportsUiState, onEvent: (ReportsEvent) -> Unit, modifier: Modifier = Modifier) {
    val merchants = (state.merchants as? ReportOptions.Loaded)?.options.orEmpty()
    LookupField(
        label = stringResource(R.string.reports_merchant_label),
        value = merchantValue(state.merchants, state.selectedMerchantId),
        options = merchants,
        optionLabel = { it.name },
        onSelect = { onEvent(ReportsEvent.MerchantSelected(it.id)) },
        enabled = merchants.isNotEmpty(),
        supportingText = stringResource(R.string.reports_merchant_required).takeIf { state.selectedMerchantId == null },
        failedMessage = stringResource(R.string.reports_merchants_failed).takeIf { state.merchants == ReportOptions.Failed },
        onRetry = { onEvent(ReportsEvent.RetryMerchants) },
        modifier = modifier
    )
}

@Composable
fun OutletField(state: ReportsUiState, onEvent: (ReportsEvent) -> Unit, modifier: Modifier = Modifier) {
    val outlets = state.outlets as? ReportOptions.Loaded
    LookupField(
        label = stringResource(R.string.reports_outlet_label),
        value = outletValue(state.outlets, state.selectedOutletId),
        options = listOf(null) + outlets?.options.orEmpty(),
        optionLabel = { outletText(it?.name) },
        onSelect = { onEvent(ReportsEvent.OutletSelected(it?.id)) },
        enabled = state.selectedMerchantId != null && outlets != null,
        failedMessage = stringResource(R.string.reports_outlets_failed).takeIf { state.outlets == ReportOptions.Failed },
        onRetry = { onEvent(ReportsEvent.RetryOutlets) },
        modifier = modifier
    )
}

@Composable
private fun <T> LookupField(
    label: String,
    value: String,
    options: List<T>,
    optionLabel: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    enabled: Boolean,
    failedMessage: String?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SelectField(
            label = label,
            value = value,
            options = options,
            optionLabel = optionLabel,
            onSelect = onSelect,
            enabled = enabled,
            supportingText = supportingText
        )
        failedMessage?.let {
            MessageBanner(message = it, actionLabel = stringResource(R.string.reports_retry), onAction = onRetry)
        }
    }
}

@Composable
private fun merchantValue(merchants: ReportOptions, selectedId: Long?): String = when (merchants) {
    ReportOptions.Loading -> stringResource(R.string.reports_merchants_loading)
    ReportOptions.Failed -> ""
    is ReportOptions.Loaded -> when {
        merchants.options.isEmpty() -> stringResource(R.string.reports_merchants_empty)
        else -> merchants.options.firstOrNull { it.id == selectedId }?.name.orEmpty()
    }
}

@Composable
private fun outletValue(outlets: ReportOptions, selectedId: Long?): String = when (outlets) {
    ReportOptions.Loading -> stringResource(R.string.reports_outlets_loading)
    ReportOptions.Failed -> outletText(null)
    is ReportOptions.Loaded -> outletText(outlets.options.firstOrNull { it.id == selectedId }?.name)
}
