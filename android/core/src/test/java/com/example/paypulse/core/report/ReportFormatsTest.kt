package com.example.paypulse.core.report

import com.example.paypulse.core.report.fake.FakeReportFormat
import com.example.paypulse.core.report.fake.SampleReport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream

class ReportFormatsTest {

    @Test
    fun discovery_returnsTheRegisteredFakeFormat() {
        val fake = ReportFormats.available().single { it.id == "fake" }

        assertTrue(fake is FakeReportFormat)
        assertEquals("txt", fake.fileExtension)
        assertEquals("text/plain", fake.mimeType)
    }

    @Test
    fun discovery_returnsTheFormatsInAStableOrderById() {
        assertEquals(listOf("another", "fake"), ReportFormats.available().map { it.id })
    }

    @Test
    fun noRegisteredFormat_givesAnEmptyList() {
        assertTrue(ReportFormats.available(object : ClassLoader(null) {}).isEmpty())
    }

    @Test
    fun aBrokenFormat_isSkippedAndTheOthersAreStillFound() {
        val formats = ReportFormats.available(ServicesFileClassLoader("formats/with-broken-format"))

        assertEquals(listOf("another", "fake"), formats.map { it.id })
    }

    @Test(expected = IllegalStateException::class)
    fun twoFormatsWithTheSameId_areRejected() {
        ReportFormats.available(ServicesFileClassLoader("formats/with-duplicate-id"))
    }

    @Test
    fun fakeFormat_exportsTheMerchantAndEveryTransaction() {
        val output = ByteArrayOutputStream()
        FakeReportFormat().export(SampleReport.weekly, output)

        val lines = output.toString(Charsets.UTF_8.name()).lines().filter { it.isNotEmpty() }
        assertEquals("Konzum d.d.", lines.first())
        assertEquals(3 + SampleReport.weekly.transactions.size, lines.size)
    }
}
