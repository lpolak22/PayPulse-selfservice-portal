package com.example.paypulse.report.csv

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.paypulse.core.report.Report
import com.example.paypulse.core.report.ReportFormat
import java.io.OutputStream

class CsvReportFormat : ReportFormat {
    override val id = "csv"
    override val label = "CSV"
    override val fileExtension = "csv"
    override val mimeType = "text/csv"

    @Composable
    override fun Preview(report: Report, modifier: Modifier) {
        BasicText(label, modifier)
    }

    override fun export(report: Report, output: OutputStream) {
        CsvReportWriter.write(report, output)
    }
}
