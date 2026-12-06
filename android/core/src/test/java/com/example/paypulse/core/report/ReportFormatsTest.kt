package com.example.paypulse.core.report

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportFormatsTest {

    @Test
    fun discovery_returnsEveryRegisteredFormat() {
        val formats = ReportFormats.available()

        assertTrue(formats.single { it.id == "zulu" } is ZuluTestFormat)
        assertTrue(formats.single { it.id == "another" } is AnotherTestFormat)
    }

    @Test
    fun discovery_returnsTheFormatsInAStableOrderById() {
        assertEquals(listOf("another", "zulu"), ReportFormats.available().map { it.id })
    }

    @Test
    fun noRegisteredFormat_givesAnEmptyList() {
        assertTrue(ReportFormats.available(object : ClassLoader(null) {}).isEmpty())
    }

    @Test
    fun aBrokenFormat_isSkippedAndTheOthersAreStillFound() {
        val formats = ReportFormats.available(ServicesFileClassLoader("formats/with-broken-format"))

        assertEquals(listOf("another", "zulu"), formats.map { it.id })
    }

    @Test(expected = IllegalStateException::class)
    fun twoFormatsWithTheSameId_areRejected() {
        ReportFormats.available(ServicesFileClassLoader("formats/with-duplicate-id"))
    }
}
