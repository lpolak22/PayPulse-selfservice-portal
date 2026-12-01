package com.example.paypulse.core.report.fake

import com.example.paypulse.core.report.Report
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

    val weekly: Report = Report(
        header = ReportHeader(
            type = ReportType.WEEKLY,
            merchant = ReportMerchant(id = 1, name = "Konzum d.d."),
            period = ReportPeriod(LocalDate.of(2026, 11, 23), LocalDate.of(2026, 11, 29)),
            outlets = listOf(outlet)
        ),
        rows = listOf(ReportRow(LocalDate.of(2026, 11, 23), outlet, count = 2, amount = BigDecimal("57.40"))),
        totals = ReportTotals(count = 2, amount = BigDecimal("57.40"), currency = "EUR"),
        transactions = listOf(
            transaction(1, "2026-11-24T09:15:00Z", "12.50"),
            transaction(2, "2026-11-27T17:42:00Z", "44.90")
        )
    )

    private fun transaction(id: Long, at: String, amount: String) = ReportTransaction(
        id = id,
        transactionAt = Instant.parse(at),
        outletName = outlet.name,
        terminalId = "T0000001",
        cardBrand = "VISA",
        maskedPan = "411111******1111",
        type = "SALE",
        status = "APPROVED",
        amount = BigDecimal(amount),
        currency = "EUR"
    )
}
