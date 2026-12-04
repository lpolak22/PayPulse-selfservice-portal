package com.example.paypulse.core.report

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import java.io.OutputStream

open class TestFormat(
    override val id: String,
    override val label: String = id,
    override val fileExtension: String = "dat",
    override val mimeType: String = "application/octet-stream"
) : ReportFormat {

    @Composable
    override fun Preview(report: Report, modifier: Modifier) = Unit

    override fun export(report: Report, output: OutputStream) = Unit
}

class AnotherTestFormat : TestFormat("another")

class ZuluTestFormat : TestFormat("zulu")

class DuplicateIdTestFormat : TestFormat("another")
