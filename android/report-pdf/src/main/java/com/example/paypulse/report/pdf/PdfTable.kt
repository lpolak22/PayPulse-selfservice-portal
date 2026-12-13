package com.example.paypulse.report.pdf

import com.example.paypulse.core.report.ReportTransaction

internal class PdfColumn(
    val title: String,
    val width: Float,
    val alignRight: Boolean = false,
    val value: (ReportTransaction) -> String
)

internal object PdfTable {
    const val EMPTY_MESSAGE = "Nema transakcija u odabranom razdoblju."

    val columns: List<PdfColumn> = listOf(
        PdfColumn("Datum i vrijeme", 82f) { PdfText.dateTime(it.transactionAt) },
        PdfColumn("Prodajno mjesto", 100f) { it.outletName },
        PdfColumn("Terminal", 58f) { it.terminalId ?: "–" },
        PdfColumn("Kartica", 85f) { PdfText.card(it.cardBrand, it.maskedPan) },
        PdfColumn("Vrsta", 62f) { PdfText.transactionType(it.type) },
        PdfColumn("Status", 52f) { PdfText.status(it.status) },
        PdfColumn("Iznos", 76f, alignRight = true) { PdfText.amount(it.amount, it.currency) }
    )

    fun cells(transaction: ReportTransaction): List<String> = columns.map { it.value(transaction) }
}
