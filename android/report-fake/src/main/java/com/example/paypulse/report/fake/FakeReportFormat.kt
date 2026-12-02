package com.example.paypulse.report.fake

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.paypulse.core.report.Report
import com.example.paypulse.core.report.ReportFormat
import java.io.OutputStream

class FakeReportFormat : ReportFormat {
    override val id = "fake"
    override val label = "Fake"
    override val fileExtension = "txt"
    override val mimeType = "text/plain"

    @Composable
    override fun Preview(report: Report, modifier: Modifier) {
        Column(modifier) {
            summaryLines(report).forEach { BasicText(it) }
        }
    }

    override fun export(report: Report, output: OutputStream) {
        val lines = summaryLines(report) + report.transactions.map { "${it.transactionAt};${it.outletName};${it.amount}" }
        output.write(lines.joinToString(separator = "\n", postfix = "\n").toByteArray(Charsets.UTF_8))
    }

    private fun summaryLines(report: Report): List<String> = with(report) {
        listOf(
            header.merchant.name,
            "${header.type} ${header.period.from} - ${header.period.to}",
            "${totals.amounts.saleCount} / ${totals.amounts.gross} ${totals.currency}"
        )
    }
}
