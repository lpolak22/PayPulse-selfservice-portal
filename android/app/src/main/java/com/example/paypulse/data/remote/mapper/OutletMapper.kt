package com.example.paypulse.data.remote.mapper

import com.example.paypulse.data.remote.dto.OutletDetailsDto
import com.example.paypulse.data.remote.dto.OutletDto
import com.example.paypulse.data.remote.dto.OutletTerminalDto
import com.example.paypulse.data.remote.dto.PageResponseDto
import com.example.paypulse.domain.outlet.Outlet
import com.example.paypulse.domain.outlet.OutletDetails
import com.example.paypulse.domain.outlet.OutletMerchant
import com.example.paypulse.domain.outlet.OutletPage
import com.example.paypulse.domain.outlet.OutletStatus
import com.example.paypulse.domain.terminal.Terminal
import com.example.paypulse.domain.terminal.TerminalStatus

fun PageResponseDto<OutletDto>.toOutletPage(): OutletPage = OutletPage(
    items = items.map { it.toOutlet() },
    page = page,
    pageSize = pageSize,
    total = total
)

fun OutletDto.toOutlet(): Outlet = Outlet(
    id = id,
    outletId = outletId.orNullIfBlank(),
    name = name,
    address = address.orNullIfBlank(),
    city = city.orNullIfBlank(),
    postalCode = postalCode.orNullIfBlank(),
    status = outletStatusOrNull(status),
    terminalCount = terminalCount
)

fun OutletDetailsDto.toOutletDetails(): OutletDetails = OutletDetails(
    id = id,
    outletId = outletId.orNullIfBlank(),
    name = name,
    address = address.orNullIfBlank(),
    city = city.orNullIfBlank(),
    postalCode = postalCode.orNullIfBlank(),
    country = country.orNullIfBlank(),
    phone = phone.orNullIfBlank(),
    email = email.orNullIfBlank(),
    status = outletStatusOrNull(status),
    merchant = OutletMerchant(id = merchant.id, name = merchant.name),
    terminals = terminals.map { it.toTerminal(outletName = name, merchantName = merchant.name) }
)

private fun OutletTerminalDto.toTerminal(outletName: String, merchantName: String): Terminal = Terminal(
    id = id,
    terminalId = terminalId,
    type = type.trim(),
    status = TerminalStatus.fromApi(status),
    rawStatus = status.trim(),
    outletName = outletName,
    merchantName = merchantName
)

private fun outletStatusOrNull(value: String?): OutletStatus? =
    OutletStatus.entries.firstOrNull { it.name.equals(value, ignoreCase = true) }

private fun String?.orNullIfBlank(): String? = this?.trim()?.takeIf { it.isNotEmpty() }
