package com.example.paypulse.report.csv

import com.example.paypulse.core.report.Report
import com.example.paypulse.core.report.ReportAmounts
import com.example.paypulse.core.report.ReportHeader
import com.example.paypulse.core.report.ReportMerchant
import com.example.paypulse.core.report.ReportOutlet
import com.example.paypulse.core.report.ReportPeriod
import com.example.paypulse.core.report.ReportRow
import com.example.paypulse.core.report.ReportTotals
import com.example.paypulse.core.report.ReportTransaction
import com.example.paypulse.core.report.ReportType
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

internal object TestReports {
    private val week = ReportPeriod(LocalDate.of(2026, 11, 23), LocalDate.of(2026, 11, 29))
    private val ilica = ReportOutlet(id = 1, name = "Konzum; Ilica")
    private val approvedAmounts = ReportAmounts(saleCount = 1, refundCount = 0, gross = BigDecimal("12.50"), refunds = BigDecimal.ZERO)

    fun weekly(transactions: List<ReportTransaction> = listOf(approved(), declined())): Report = Report(
        header = ReportHeader(
            type = ReportType.WEEKLY,
            merchant = ReportMerchant(id = 1, name = "Žabica d.o.o."),
            period = week,
            outlets = listOf(ilica),
            generatedAt = Instant.parse("2026-11-30T08:00:00Z")
        ),
        rows = listOf(ReportRow(period = week, outlet = ilica, amounts = approvedAmounts)),
        totals = ReportTotals(amounts = approvedAmounts, currency = "EUR"),
        transactions = transactions
    )

    fun approved(maskedPan: String? = "478560******9947"): ReportTransaction = ReportTransaction(
        id = 1,
        transactionAt = Instant.parse("2026-11-24T09:15:00Z"),
        outletName = ilica.name,
        terminalId = "T0000001",
        cardBrand = "VISA",
        maskedPan = maskedPan,
        type = "SALE",
        status = "APPROVED",
        amount = BigDecimal("12.50"),
        currency = "EUR",
        authCode = "071035",
        rrn = "632016120310"
    )

    fun declined(): ReportTransaction = ReportTransaction(
        id = 2,
        transactionAt = Instant.parse("2026-11-25T17:42:00Z"),
        outletName = "Đakovačka \"Škola\" Čakovec",
        terminalId = "T0000002",
        cardBrand = "MASTERCARD",
        maskedPan = "535522******0001",
        type = "SALE",
        status = "DECLINED",
        amount = BigDecimal("44.90"),
        currency = "EUR",
        authCode = null,
        rrn = "632016120311"
    )
}
