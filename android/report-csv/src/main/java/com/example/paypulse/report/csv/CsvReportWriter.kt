package com.example.paypulse.report.csv

import com.example.paypulse.core.report.Report
import com.example.paypulse.core.report.ReportAmounts
import com.example.paypulse.core.report.ReportRow
import com.example.paypulse.core.report.ReportTotals
import com.example.paypulse.core.report.ReportTransaction
import java.io.OutputStream

internal object CsvReportWriter {
    private val BOM = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())
    private const val NEW_LINE = "\r\n"
    private const val TOTAL_LABEL = "Ukupno"
    private val TRANSACTION_HEADER = listOf(
        "Datum i vrijeme", "Prodajno mjesto", "Terminal", "Kartica", "Broj kartice",
        "Vrsta", "Status", "Iznos", "Valuta", "Autorizacijski kod", "RRN"
    )
    private val SUMMARY_HEADER = listOf(
        "Od", "Do", "Prodajno mjesto", "Broj prodaja", "Broj povrata", "Promet", "Povrati", "Valuta"
    )

    fun write(report: Report, output: OutputStream) {
        output.write(BOM)
        val writer = output.writer(Charsets.UTF_8)
        lines(report).forEach { line ->
            writer.write(line)
            writer.write(NEW_LINE)
        }
        writer.flush()
    }

    private fun lines(report: Report): List<String> =
        transactionLines(report.transactions) + "" + summaryLines(report)

    private fun transactionLines(transactions: List<ReportTransaction>): List<String> =
        listOf(header(TRANSACTION_HEADER)) + transactions.map(::transactionLine)

    private fun transactionLine(transaction: ReportTransaction): String = with(transaction) {
        CsvValues.line(
            listOf(
                CsvValues.dateTime(transactionAt),
                CsvValues.text(outletName),
                CsvValues.text(terminalId),
                CsvValues.text(cardBrand),
                CsvValues.text(CsvValues.cardNumber(maskedPan)),
                CsvValues.text(type),
                CsvValues.text(status),
                CsvValues.amount(amount),
                CsvValues.text(currency),
                CsvValues.text(authCode),
                CsvValues.text(rrn)
            )
        )
    }

    private fun summaryLines(report: Report): List<String> =
        listOf(header(SUMMARY_HEADER)) +
            report.rows.map { summaryLine(it, report.totals.currency) } +
            totalLine(report.totals)

    private fun summaryLine(row: ReportRow, currency: String): String =
        CsvValues.line(
            listOf(CsvValues.date(row.period.from), CsvValues.date(row.period.to), CsvValues.text(row.outlet.name)) +
                amountValues(row.amounts) + CsvValues.text(currency)
        )

    private fun totalLine(totals: ReportTotals): String =
        CsvValues.line(listOf(TOTAL_LABEL, "", "") + amountValues(totals.amounts) + CsvValues.text(totals.currency))

    private fun amountValues(amounts: ReportAmounts): List<String> = listOf(
        CsvValues.count(amounts.saleCount),
        CsvValues.count(amounts.refundCount),
        CsvValues.amount(amounts.gross),
        CsvValues.amount(amounts.refunds)
    )

    private fun header(names: List<String>): String = CsvValues.line(names.map(CsvValues::text))
}
