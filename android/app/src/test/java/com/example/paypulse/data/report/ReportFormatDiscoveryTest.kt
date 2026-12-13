package com.example.paypulse.data.report

import com.example.paypulse.core.report.ReportFormats
import org.junit.Assert.assertEquals
import org.junit.Test

class ReportFormatDiscoveryTest {

    private val formats = ReportFormats.available()

    @Test
    fun app_findsTheCsvAndPdfModulesThroughDiscovery() {
        assertEquals(setOf("csv", "pdf"), formats.map { it.id }.toSet())
    }

    @Test
    fun everyFormat_hasItsOwnFileTypeForSavingAndSharing() {
        val byId = formats.associateBy { it.id }

        assertEquals("text/csv", byId.getValue("csv").mimeType)
        assertEquals("csv", byId.getValue("csv").fileExtension)
        assertEquals("application/pdf", byId.getValue("pdf").mimeType)
        assertEquals("pdf", byId.getValue("pdf").fileExtension)
    }
}
