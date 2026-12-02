package com.example.paypulse.core.report

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import java.io.OutputStream

interface ReportFormat {
    val id: String
    val label: String
    val fileExtension: String
    val mimeType: String

    @Composable
    fun Preview(report: Report, modifier: Modifier)

    fun export(report: Report, output: OutputStream)
}
