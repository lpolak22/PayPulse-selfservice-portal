package com.example.paypulse.report.pdf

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
    private val outlet = ReportOutlet(id = 7, name = "Pekara Šećerić Đakovo")
    private val month = ReportPeriod(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30))
    private val amounts = ReportAmounts(saleCount = 1520, refundCount = 3, gross = BigDecimal("12345.67"), refunds = BigDecimal("89.10"))

    fun monthly(transactionCount: Int): Report = Report(
        header = ReportHeader(
            type = ReportType.MONTHLY,
            merchant = ReportMerchant(id = 3, name = "Čokolada i žito d.o.o."),
            period = month,
            outlets = listOf(outlet),
            generatedAt = Instant.parse("2026-12-01T08:00:00Z")
        ),
        rows = listOf(ReportRow(month, outlet, amounts)),
        totals = ReportTotals(amounts, currency = "EUR"),
        transactions = (1..transactionCount).map(::transaction)
    )

    private fun transaction(id: Int) = ReportTransaction(
        id = id.toLong(),
        transactionAt = Instant.parse("2026-11-02T09:00:00Z").plusSeconds(id * 600L),
        outletName = outlet.name,
        terminalId = "T0000007",
        cardBrand = "VISA",
        maskedPan = "4111111111111111",
        type = if (id % 10 == 0) "REFUND" else "SALE",
        status = "APPROVED",
        amount = BigDecimal("1234.50"),
        currency = "EUR",
        authCode = "A$id",
        rrn = "6330000$id"
    )
}
