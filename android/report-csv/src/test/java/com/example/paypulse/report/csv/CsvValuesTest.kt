package com.example.paypulse.report.csv

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

class CsvValuesTest {

    @Test
    fun plainText_isWrittenAsItIs() {
        assertEquals("Konzum Ilica", CsvValues.text("Konzum Ilica"))
    }

    @Test
    fun croatianLettersAndCommas_areKeptWithoutQuotes() {
        assertEquals("Čakovec, Đakovo, Šibenik, Žabljak, Ćićarija", CsvValues.text("Čakovec, Đakovo, Šibenik, Žabljak, Ćićarija"))
    }

    @Test
    fun textWithSemicolon_isQuoted() {
        assertEquals("\"Konzum; Ilica 1\"", CsvValues.text("Konzum; Ilica 1"))
    }

    @Test
    fun textWithQuotes_isQuotedAndTheQuotesAreDoubled() {
        assertEquals("\"Caffe bar \"\"Kod Ive\"\"\"", CsvValues.text("Caffe bar \"Kod Ive\""))
    }

    @Test
    fun textWithNewLine_isQuoted() {
        assertEquals("\"Ilica 1\nZagreb\"", CsvValues.text("Ilica 1\nZagreb"))
    }

    @Test
    fun missingText_isEmpty() {
        assertEquals("", CsvValues.text(null))
    }

    @Test
    fun amount_usesDecimalCommaAndTwoDecimals() {
        assertEquals("1234,50", CsvValues.amount(BigDecimal("1234.5")))
    }

    @Test
    fun negativeAmount_keepsTheMinus() {
        assertEquals("-12,50", CsvValues.amount(BigDecimal("-12.5")))
    }

    @Test
    fun amount_isRoundedHalfUp() {
        assertEquals("0,01", CsvValues.amount(BigDecimal("0.005")))
    }

    @Test
    fun largeAmount_hasNoThousandsSeparator() {
        assertEquals("1250000,00", CsvValues.amount(BigDecimal("1250000")))
    }

    @Test
    fun date_isWrittenAsIsoDate() {
        assertEquals("2026-12-06", CsvValues.date(LocalDate.of(2026, 12, 6)))
    }

    @Test
    fun dateTimeInWinter_isShownInZagrebTime() {
        assertEquals("2026-12-06 14:32:05", CsvValues.dateTime(Instant.parse("2026-12-06T13:32:05Z")))
    }

    @Test
    fun dateTimeInSummer_isShownInZagrebTime() {
        assertEquals("2026-07-01 12:00:00", CsvValues.dateTime(Instant.parse("2026-07-01T10:00:00Z")))
    }

    @Test
    fun maskedCardNumber_isKept() {
        assertEquals("478560******9947", CsvValues.cardNumber("478560******9947"))
    }

    @Test
    fun fullCardNumber_isMaskedSixPlusFour() {
        assertEquals("411111******1111", CsvValues.cardNumber("4111 1111 1111 1111"))
    }

    @Test
    fun missingCardNumber_staysMissing() {
        assertEquals(null, CsvValues.cardNumber(null))
    }

    @Test
    fun line_joinsValuesWithSemicolons() {
        assertEquals("a;\"b;c\";", CsvValues.line(listOf("a", CsvValues.text("b;c"), CsvValues.text(null))))
    }
}
