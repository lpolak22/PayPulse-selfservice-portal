package com.example.paypulse.report.pdf

import com.example.paypulse.core.report.ReportFormats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfReportFormatTest {

    @Test
    fun describesAPdfFile() {
        val format = PdfReportFormat()

        assertEquals("pdf", format.id)
        assertEquals("PDF", format.label)
        assertEquals("pdf", format.fileExtension)
        assertEquals("application/pdf", format.mimeType)
    }

    @Test
    fun discovery_findsThePdfFormat() {
        val format = ReportFormats.available().single()

        assertTrue(format is PdfReportFormat)
    }
}
