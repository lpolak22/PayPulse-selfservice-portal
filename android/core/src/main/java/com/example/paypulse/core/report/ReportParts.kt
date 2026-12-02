package com.example.paypulse.core.report

import java.math.BigDecimal
import java.time.Instant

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
    val outlets: List<ReportOutlet>,
    val generatedAt: Instant
)

data class ReportRow(
    val period: ReportPeriod,
    val outlet: ReportOutlet,
    val amounts: ReportAmounts
)

data class ReportTotals(
    val amounts: ReportAmounts,
    val currency: String
)

data class ReportAmounts(
    val saleCount: Int,
    val refundCount: Int,
    val gross: BigDecimal,
    val refunds: BigDecimal
) {
    val net: BigDecimal
        get() = gross - refunds
}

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
    val currency: String,
    val authCode: String?,
    val rrn: String?
)
