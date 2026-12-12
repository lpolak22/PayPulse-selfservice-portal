package com.example.paypulse.ui.outlets.details

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.paypulse.R
import com.example.paypulse.domain.outlet.OutletDetails
import com.example.paypulse.domain.terminal.Terminal
import com.example.paypulse.ui.components.CroatianFormat
import com.example.paypulse.ui.components.DetailRow
import com.example.paypulse.ui.components.DetailSection
import com.example.paypulse.ui.components.SectionTitle
import com.example.paypulse.ui.components.StatusMessage
import com.example.paypulse.ui.outlets.OutletStatusBadge
import com.example.paypulse.ui.terminals.TerminalRow

private val SectionSpacing = Modifier.padding(top = 12.dp)

@Composable
internal fun OutletDetailsContent(details: OutletDetails, onEvent: (OutletDetailsEvent) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") { OutletHeader(details = details) }
        item(key = "info") { InfoSection(details = details) }
        item(key = "contact") { ContactSection(details = details, onEvent = onEvent) }
        item(key = "transactions") { TransactionsButton(details = details, onEvent = onEvent) }
        item(key = "terminals-title") { TerminalsTitle(count = details.terminals.size) }
        terminalItems(terminals = details.terminals, onEvent = onEvent)
    }
}

private fun LazyListScope.terminalItems(terminals: List<Terminal>, onEvent: (OutletDetailsEvent) -> Unit) {
    if (terminals.isEmpty()) {
        item(key = "no-terminals") { NoTerminalsMessage() }
        return
    }
    items(items = terminals, key = { it.id }) { terminal ->
        TerminalRow(terminal = terminal, onClick = { onEvent(OutletDetailsEvent.TerminalClicked(terminal.id)) })
    }
}

@Composable
private fun OutletHeader(details: OutletDetails) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = details.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        OutletStatusBadge(status = details.status)
    }
}

@Composable
private fun InfoSection(details: OutletDetails) {
    DetailSection(
        title = stringResource(R.string.outlet_details_section_info),
        rows = listOf(
            { ValueRow(R.string.outlet_details_id_label, details.outletId) },
            { ValueRow(R.string.outlet_details_merchant_label, details.merchant.name) }
        ),
        modifier = SectionSpacing
    )
}

@Composable
private fun ContactSection(details: OutletDetails, onEvent: (OutletDetailsEvent) -> Unit) {
    DetailSection(
        title = stringResource(R.string.outlet_details_section_contact),
        rows = listOf(
            { ValueRow(R.string.outlet_details_address_label, details.address) },
            { ValueRow(R.string.outlet_details_city_label, details.city) },
            { ValueRow(R.string.outlet_details_postal_code_label, details.postalCode) },
            { ValueRow(R.string.outlet_details_country_label, details.country) },
            { PhoneRow(phone = details.phone, onEvent = onEvent) },
            { EmailRow(email = details.email, onEvent = onEvent) }
        ),
        modifier = SectionSpacing
    )
}

@Composable
private fun TransactionsButton(details: OutletDetails, onEvent: (OutletDetailsEvent) -> Unit) {
    OutlinedButton(
        onClick = { onEvent(OutletDetailsEvent.TransactionsClicked(details.id, details.name)) },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_swap_horiz),
            contentDescription = null,
            modifier = Modifier.size(ButtonDefaults.IconSize)
        )
        Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
        Text(text = stringResource(R.string.outlet_details_transactions))
    }
}

@Composable
private fun ValueRow(@StringRes label: Int, value: String?) {
    DetailRow(
        label = stringResource(label),
        value = value ?: stringResource(R.string.outlet_details_missing_value),
        valueDescription = if (value == null) stringResource(R.string.outlet_details_missing_value_description) else null
    )
}

@Composable
private fun PhoneRow(phone: String?, onEvent: (OutletDetailsEvent) -> Unit) {
    if (phone == null) {
        ValueRow(R.string.outlet_details_phone_label, null)
    } else {
        ContactLinkRow(
            label = stringResource(R.string.outlet_details_phone_label),
            value = phone,
            icon = R.drawable.ic_phone,
            onClickLabel = stringResource(R.string.outlet_details_call),
            onClick = { onEvent(OutletDetailsEvent.ContactClicked(ContactLink.Phone(phone))) }
        )
    }
}

@Composable
private fun EmailRow(email: String?, onEvent: (OutletDetailsEvent) -> Unit) {
    if (email == null) {
        ValueRow(R.string.outlet_details_email_label, null)
    } else {
        ContactLinkRow(
            label = stringResource(R.string.outlet_details_email_label),
            value = email,
            icon = R.drawable.ic_mail,
            onClickLabel = stringResource(R.string.outlet_details_send_email),
            onClick = { onEvent(OutletDetailsEvent.ContactClicked(ContactLink.Email(email))) }
        )
    }
}

@Composable
private fun TerminalsTitle(count: Int) {
    SectionTitle(
        title = stringResource(R.string.outlet_details_section_terminals, CroatianFormat.count(count)),
        modifier = SectionSpacing
    )
}

@Composable
private fun NoTerminalsMessage() {
    StatusMessage(
        icon = R.drawable.ic_point_of_sale,
        title = stringResource(R.string.outlet_details_no_terminals_title),
        body = stringResource(R.string.outlet_details_no_terminals_body)
    )
}
