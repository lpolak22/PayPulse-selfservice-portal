package com.example.paypulse.core.report

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import java.io.OutputStream

class AnotherTestFormat : ReportFormat {
    override val id = "another"
    override val label = "Another"
    override val fileExtension = "dat"
    override val mimeType = "application/octet-stream"

    @Composable
    override fun Preview(report: Report, modifier: Modifier) = Unit

    override fun export(report: Report, output: OutputStream) = Unit
}
