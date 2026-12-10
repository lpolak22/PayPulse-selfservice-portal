package com.example.paypulse.ui.outlets.details

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.example.paypulse.domain.outlet.OutletDetails
import com.example.paypulse.domain.outlet.OutletError
import com.example.paypulse.domain.outlet.OutletMerchant
import com.example.paypulse.domain.outlet.OutletStatus
import com.example.paypulse.domain.terminal.Terminal
import com.example.paypulse.domain.terminal.TerminalStatus
import com.example.paypulse.ui.theme.PayPulseTheme

private const val PREVIEW_OUTLET = "PM Ilica 12"
private const val PREVIEW_MERCHANT = "Trgovina Kvadrat d.o.o."

private fun previewTerminal(id: Long, tid: String, type: String, status: TerminalStatus) =
    Terminal(id, tid, type, status, status.name, PREVIEW_OUTLET, PREVIEW_MERCHANT)

private val previewDetails = OutletDetails(
    id = 1,
    outletId = "PM-0001",
    name = PREVIEW_OUTLET,
    address = "Ilica 12",
    city = "Zagreb",
    postalCode = "10000",
    country = "HR",
    phone = "+385 1 234 5678",
    email = "ilica12@kvadrat.hr",
    status = OutletStatus.ACTIVE,
    merchant = OutletMerchant(id = 1, name = PREVIEW_MERCHANT),
    terminals = listOf(
        previewTerminal(1, "TK000101", "POS", TerminalStatus.ACTIVE),
        previewTerminal(2, "TK000102", "SoftPOS V2", TerminalStatus.SUSPENDED),
        previewTerminal(3, "TK000103", "ECR", TerminalStatus.PREPARED)
    )
)

@PreviewLightDark
@Composable
private fun FilledPreview() = DetailsPreview(OutletDetailsUiState.Loaded(previewDetails))

@PreviewLightDark
@Composable
private fun NoTerminalsPreview() =
    DetailsPreview(OutletDetailsUiState.Loaded(previewDetails.copy(terminals = emptyList())))

@PreviewLightDark
@Composable
private fun MissingContactPreview() = DetailsPreview(
    OutletDetailsUiState.Loaded(
        previewDetails.copy(address = null, postalCode = null, country = null, phone = null, email = null, status = null)
    )
)

@PreviewLightDark
@Composable
private fun LongNamesPreview() = DetailsPreview(
    OutletDetailsUiState.Loaded(
        previewDetails.copy(
            name = "Prodajno mjesto Avenue Mall Zagreb, prizemlje, ulaz sjever",
            merchant = OutletMerchant(id = 1, name = "Hrvatska trgovačka i ugostiteljska grupa d.o.o."),
            email = "prodajno.mjesto.avenue.mall.zagreb@trgovacka-grupa.hr",
            status = OutletStatus.HOLD
        )
    )
)

@PreviewLightDark
@Composable
private fun LoadingPreview() = DetailsPreview(OutletDetailsUiState.Loading)

@PreviewLightDark
@Composable
private fun NotFoundPreview() = DetailsPreview(OutletDetailsUiState.NotFound)

@PreviewLightDark
@Composable
private fun NetworkErrorPreview() = DetailsPreview(OutletDetailsUiState.Error(OutletError.NETWORK))

@Composable
private fun DetailsPreview(state: OutletDetailsUiState) {
    PayPulseTheme {
        OutletDetailsScreen(state = state, onEvent = {})
    }
}
