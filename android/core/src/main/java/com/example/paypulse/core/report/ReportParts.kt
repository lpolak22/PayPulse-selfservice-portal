package com.example.paypulse.core.report

import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

data class ReportMerchant(
    val id: Long,
    val name: String
)

data class ReportOutlet(
    val id: Long,
    val name: String
)

data class ReportHeader(
    val type: ReportType,
    val merchant: ReportMerchant,
    val period: ReportPeriod,
    val outlets: List<ReportOutlet>
)

data class ReportRow(
    val periodStart: LocalDate,
    val outlet: ReportOutlet,
    val count: Int,
    val amount: BigDecimal
)

data class ReportTotals(
    val count: Int,
    val amount: BigDecimal,
    val currency: String
)

data class ReportTransaction(
    val id: Long,
    val transactionAt: Instant,
    val outletName: String,
    val terminalId: String?,
    val cardBrand: String,
    val maskedPan: String?,
    val type: String,
    val status: String,
    val amount: BigDecimal,
    val currency: String
)
