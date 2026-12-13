package com.example.paypulse.ui.outlets.details

import com.example.paypulse.domain.outlet.OutletDetails
import com.example.paypulse.domain.outlet.OutletMerchant
import com.example.paypulse.domain.outlet.OutletStatus
import com.example.paypulse.domain.terminal.Terminal
import com.example.paypulse.domain.terminal.TerminalStatus

private const val OUTLET_NAME = "PM Ilica 12"
private const val MERCHANT_NAME = "Trgovina Kvadrat d.o.o."

val ilicaFirstTerminal = Terminal(21, "TK000101", "POS", TerminalStatus.ACTIVE, "ACTIVE", OUTLET_NAME, MERCHANT_NAME)
val ilicaSecondTerminal = Terminal(22, "TK000102", "SoftPOS", TerminalStatus.BLOCKED, "BLOCKED", OUTLET_NAME, MERCHANT_NAME)

fun outletDetails(
    id: Long = 11,
    terminals: List<Terminal> = listOf(ilicaFirstTerminal, ilicaSecondTerminal)
) = OutletDetails(
    id = id,
    outletId = "PM-0001",
    name = OUTLET_NAME,
    address = "Ilica 12",
    city = "Zagreb",
    postalCode = "10000",
    country = "Hrvatska",
    phone = "+385 1 234 5678",
    email = "ilica@kvadrat.example",
    status = OutletStatus.ACTIVE,
    merchant = OutletMerchant(id = 7, name = MERCHANT_NAME),
    terminals = terminals
)
