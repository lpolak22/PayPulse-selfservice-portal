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

internal object CsvPreviewSample {
    private val day = ReportPeriod(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 1))
    private val outlet = ReportOutlet(id = 1, name = "Konzum Ilica")
    private val amounts = ReportAmounts(saleCount = 2, refundCount = 0, gross = BigDecimal("57.40"), refunds = BigDecimal.ZERO)

    val report = Report(
        header = ReportHeader(
            type = ReportType.DAILY,
            merchant = ReportMerchant(id = 1, name = "Konzum d.d."),
            period = day,
            outlets = listOf(outlet),
            generatedAt = Instant.parse("2026-12-02T08:00:00Z")
        ),
        rows = listOf(ReportRow(period = day, outlet = outlet, amounts = amounts)),
        totals = ReportTotals(amounts = amounts, currency = "EUR"),
        transactions = listOf(
            transaction(1, "2026-12-01T08:12:00Z", "VISA", "478560******9947", "12.50", "APPROVED"),
            transaction(2, "2026-12-01T11:40:00Z", "MASTERCARD", "535522******0001", "44.90", "APPROVED"),
            transaction(3, "2026-12-01T15:05:00Z", "MAESTRO", "676770******1234", "8.20", "DECLINED")
        )
    )

    private fun transaction(id: Long, at: String, brand: String, pan: String, amount: String, status: String) =
        ReportTransaction(
            id = id,
            transactionAt = Instant.parse(at),
            outletName = outlet.name,
            terminalId = "T0000001",
            cardBrand = brand,
            maskedPan = pan,
            type = "SALE",
            status = status,
            amount = BigDecimal(amount),
            currency = "EUR",
            authCode = "07103$id",
            rrn = "63201612031$id"
        )
}
