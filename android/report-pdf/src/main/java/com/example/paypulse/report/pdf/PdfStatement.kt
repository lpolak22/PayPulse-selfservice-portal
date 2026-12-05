package com.example.paypulse.report.pdf

import com.example.paypulse.core.report.Report
import com.example.paypulse.core.report.ReportHeader
import com.example.paypulse.core.report.ReportTotals

internal data class PdfLine(val label: String, val value: String)

internal class PdfStatement(val report: Report) {
    val title: String = "${PdfText.reportType(report.header.type)} izvještaj o prometu"
    val headerLines: List<PdfLine> = headerLines(report.header)
    val totalsTitle: String = "Ukupno"
    val totalLines: List<PdfLine> = totalLines(report.totals)
    val footerNote: String = "${report.header.merchant.name} · ${PdfText.period(report.header.period)}"
    val pages: List<PdfPage> = PdfPagination.pages(
        rowCount = report.transactions.size,
        firstPageRows = PdfLayout.rowsPerPage(PdfLayout.summaryHeight(headerLines.size, totalLines.size)),
        nextPageRows = PdfLayout.rowsPerPage()
    )

    private fun headerLines(header: ReportHeader): List<PdfLine> = listOf(
        PdfLine("Trgovac", header.merchant.name),
        PdfLine("Razdoblje", PdfText.period(header.period)),
        PdfLine("Prodajna mjesta", PdfText.outlets(header.outlets)),
        PdfLine("Izrađeno", PdfText.dateTime(header.generatedAt))
    )

    private fun totalLines(totals: ReportTotals): List<PdfLine> = with(totals.amounts) {
        listOf(
            PdfLine("Promet (bruto)", PdfText.amount(gross, totals.currency)),
            PdfLine("Broj prodaja", PdfText.count(saleCount)),
            PdfLine("Povrati", PdfText.amount(refunds, totals.currency)),
            PdfLine("Broj povrata", PdfText.count(refundCount))
        )
    }
}
