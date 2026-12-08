package com.example.paypulse.report.csv

import com.example.paypulse.core.report.Report
import com.example.paypulse.core.report.ReportAmounts
import com.example.paypulse.core.report.ReportRow
import com.example.paypulse.core.report.ReportTotals
import com.example.paypulse.core.report.ReportTransaction

internal object CsvTables {
    private const val TOTAL_LABEL = "Ukupno"
    private val TRANSACTION_HEADER = listOf(
        "Datum i vrijeme", "Prodajno mjesto", "Terminal", "Kartica", "Broj kartice",
        "Vrsta", "Status", "Iznos", "Valuta", "Autorizacijski kod", "RRN"
    )
    private val SUMMARY_HEADER = listOf(
        "Od", "Do", "Prodajno mjesto", "Broj prodaja", "Broj povrata", "Promet", "Povrati", "Valuta"
    )

    fun transactions(report: Report): CsvTable =
        CsvTable(TRANSACTION_HEADER, report.transactions.map(::transactionCells))

    fun summary(report: Report): CsvTable =
        CsvTable(
            SUMMARY_HEADER,
            report.rows.map { summaryCells(it, report.totals.currency) } + listOf(totalCells(report.totals))
        )

    private fun transactionCells(transaction: ReportTransaction): List<String> = with(transaction) {
        listOf(
            CsvValues.dateTime(transactionAt),
            outletName,
            terminalId.orEmpty(),
            cardBrand,
            CsvValues.cardNumber(maskedPan).orEmpty(),
            type,
            status,
            CsvValues.amount(amount),
            currency,
            authCode.orEmpty(),
            rrn.orEmpty()
        )
    }

    private fun summaryCells(row: ReportRow, currency: String): List<String> =
        listOf(CsvValues.date(row.period.from), CsvValues.date(row.period.to), row.outlet.name) +
            amountCells(row.amounts) + currency

    private fun totalCells(totals: ReportTotals): List<String> =
        listOf(TOTAL_LABEL, "", "") + amountCells(totals.amounts) + totals.currency

    private fun amountCells(amounts: ReportAmounts): List<String> = listOf(
        CsvValues.count(amounts.saleCount),
        CsvValues.count(amounts.refundCount),
        CsvValues.amount(amounts.gross),
        CsvValues.amount(amounts.refunds)
    )
}
