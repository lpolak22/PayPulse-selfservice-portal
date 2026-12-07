package com.example.paypulse.report.pdf

import com.example.paypulse.core.report.ReportOutlet
import com.example.paypulse.core.report.ReportPeriod
import com.example.paypulse.core.report.ReportType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

class PdfTextTest {

    @Test
    fun amount_usesDecimalCommaAndThousandsDot() {
        assertEquals("1.234.567,50 EUR", PdfText.amount(BigDecimal("1234567.5"), "EUR"))
        assertEquals("-5,00 EUR", PdfText.amount(BigDecimal("-5"), "EUR"))
    }

    @Test
    fun dateTime_isShownInZagrebTime() {
        assertEquals("24.11.2026. 10:15", PdfText.dateTime(Instant.parse("2026-11-24T09:15:00Z")))
        assertEquals("01.07.2026. 02:00", PdfText.dateTime(Instant.parse("2026-07-01T00:00:00Z")))
    }

    @Test
    fun period_showsOneDateForASingleDay() {
        val day = LocalDate.of(2026, 12, 1)
        assertEquals("01.12.2026.", PdfText.period(ReportPeriod(day, day)))
        assertEquals("23.11.2026. – 29.11.2026.", PdfText.period(ReportPeriod(LocalDate.of(2026, 11, 23), LocalDate.of(2026, 11, 29))))
    }

    @Test
    fun outlets_withoutASelection_meansAllOutlets() {
        assertEquals("Sva prodajna mjesta", PdfText.outlets(emptyList()))
        assertEquals("Konzum Ilica, Konzum Savska", PdfText.outlets(listOf(ReportOutlet(1, "Konzum Ilica"), ReportOutlet(2, "Konzum Savska"))))
    }

    @Test
    fun outlets_afterThreeNames_showsHowManyMore() {
        val outlets = (1L..8L).map { ReportOutlet(it, "PM $it") }

        assertEquals("PM 1, PM 2, PM 3", PdfText.outlets(outlets.take(3)))
        assertEquals("PM 1, PM 2, PM 3 i još 5", PdfText.outlets(outlets))
    }

    @Test
    fun labels_areCroatianAndKeepUnknownCodes() {
        assertEquals("Mjesečni", PdfText.reportType(ReportType.MONTHLY))
        assertEquals("Tehnički storno", PdfText.transactionType("TECHNICAL_REVERSAL"))
        assertEquals("Poništeno", PdfText.status("CANCELLED"))
        assertEquals("PREAUTH", PdfText.transactionType("PREAUTH"))
    }

    @Test
    fun card_showsOnlyTheLastFourDigits() {
        assertEquals("VISA **** 1111", PdfText.card("VISA", "411111******1111"))
        assertEquals("VISA **** 1111", PdfText.card("VISA", "4111111111111111"))
        assertFalse(PdfText.card("VISA", "4111111111111111").contains("411111"))
    }

    @Test
    fun card_withoutUsableDigits_showsOnlyTheBrand() {
        assertEquals("MASTERCARD", PdfText.card("MASTERCARD", null))
        assertEquals("AMEX", PdfText.card("AMEX", "3434*****10**"))
        assertEquals("–", PdfText.card("", null))
    }
}
