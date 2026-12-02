package com.example.paypulse.core.report.fake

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

object SampleReport {
    private val outlet = ReportOutlet(id = 1, name = "Konzum Ilica")
    private val week = ReportPeriod(LocalDate.of(2026, 11, 23), LocalDate.of(2026, 11, 29))
    private val amounts = ReportAmounts(saleCount = 2, refundCount = 1, gross = BigDecimal("57.40"), refunds = BigDecimal("5.00"))

    val weekly: Report = Report(
        header = ReportHeader(
            type = ReportType.WEEKLY,
            merchant = ReportMerchant(id = 1, name = "Konzum d.d."),
            period = week,
            outlets = listOf(outlet),
            generatedAt = Instant.parse("2026-12-01T08:00:00Z")
        ),
        rows = listOf(ReportRow(week, outlet, amounts)),
        totals = ReportTotals(amounts, currency = "EUR"),
        transactions = listOf(
            transaction(1, "2026-11-24T09:15:00Z", "SALE", "12.50"),
            transaction(2, "2026-11-27T17:42:00Z", "SALE", "44.90"),
            transaction(3, "2026-11-28T10:05:00Z", "REFUND", "5.00")
        )
    )

    private fun transaction(id: Long, at: String, type: String, amount: String) = ReportTransaction(
        id = id,
        transactionAt = Instant.parse(at),
        outletName = outlet.name,
        terminalId = "T0000001",
        cardBrand = "VISA",
        maskedPan = "411111******1111",
        type = type,
        status = "APPROVED",
        amount = BigDecimal(amount),
        currency = "EUR",
        authCode = "A1B2C$id",
        rrn = "63300000000$id"
    )
}
