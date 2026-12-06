package com.example.paypulse.report.fake

import com.example.paypulse.core.report.ReportFormats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream

class FakeReportFormatTest {

    @Test
    fun discovery_returnsTheRegisteredFakeFormat() {
        val fake = ReportFormats.available().single()

        assertTrue(fake is FakeReportFormat)
        assertEquals("fake", fake.id)
        assertEquals("txt", fake.fileExtension)
        assertEquals("text/plain", fake.mimeType)
    }

    @Test
    fun export_writesTheMerchantAndEveryTransaction() {
        val output = ByteArrayOutputStream()
        FakeReportFormat().export(SampleReport.weekly, output)

        val lines = output.toString(Charsets.UTF_8.name()).lines().filter { it.isNotEmpty() }
        assertEquals("Konzum d.d.", lines.first())
        assertEquals("2 / 57.40 EUR", lines[2])
        assertEquals(3 + SampleReport.weekly.transactions.size, lines.size)
    }
}
