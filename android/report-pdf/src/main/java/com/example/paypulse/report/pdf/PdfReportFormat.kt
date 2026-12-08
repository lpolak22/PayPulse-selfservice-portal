package com.example.paypulse.report.pdf

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.paypulse.core.report.Report
import com.example.paypulse.core.report.ReportFormat
import java.io.OutputStream

class PdfReportFormat : ReportFormat {
    override val id = "pdf"
    override val label = "PDF"
    override val fileExtension = "pdf"
    override val mimeType = "application/pdf"

    @Composable
    override fun Preview(report: Report, modifier: Modifier) {
        PdfPagePreview(report, modifier)
    }

    override fun export(report: Report, output: OutputStream) {
        PdfStatementWriter().write(PdfStatement(report), output)
    }
}
