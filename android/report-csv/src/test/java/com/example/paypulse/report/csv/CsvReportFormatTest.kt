package com.example.paypulse.report.csv

import com.example.paypulse.core.report.ReportFormats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvReportFormatTest {

    @Test
    fun discovery_returnsTheCsvFormat() {
        val csv = ReportFormats.available().single()

        assertTrue(csv is CsvReportFormat)
        assertEquals("csv", csv.id)
        assertEquals("CSV", csv.label)
        assertEquals("csv", csv.fileExtension)
        assertEquals("text/csv", csv.mimeType)
    }
}
