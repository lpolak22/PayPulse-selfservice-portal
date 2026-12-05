package com.example.paypulse.report.pdf

import org.junit.Assert.assertEquals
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
}
