package com.example.paypulse.report.csv

import com.example.paypulse.core.report.Report
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream

class CsvReportExportTest {

    private fun export(report: Report = TestReports.weekly()): ByteArray {
        val output = ByteArrayOutputStream()
        CsvReportFormat().export(report, output)
        return output.toByteArray()
    }

    private fun lines(report: Report = TestReports.weekly()): List<String> {
        val bytes = export(report)
        return String(bytes, 3, bytes.size - 3, Charsets.UTF_8).removeSuffix("\r\n").split("\r\n")
    }

    @Test
    fun export_startsWithTheUtf8ByteOrderMark() {
        val start = export().copyOfRange(0, 3)

        assertArrayEquals(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()), start)
    }

    @Test
    fun export_writesTheTransactionTableFirst() {
        val lines = lines()

        assertEquals(
            "Datum i vrijeme;Prodajno mjesto;Terminal;Kartica;Broj kartice;Vrsta;Status;Iznos;Valuta;Autorizacijski kod;RRN",
            lines[0]
        )
        assertEquals(
            "2026-11-24 10:15:00;\"Konzum; Ilica\";T0000001;VISA;478560******9947;SALE;APPROVED;12,50;EUR;071035;632016120310",
            lines[1]
        )
    }

    @Test
    fun valueWithQuotesAndCroatianLetters_staysInOneColumn() {
        val declined = lines()[2]

        assertEquals(
            "2026-11-25 18:42:00;\"Đakovačka \"\"Škola\"\" Čakovec\";T0000002;MASTERCARD;535522******0001;SALE;DECLINED;44,90;EUR;;632016120311",
            declined
        )
    }

    @Test
    fun summary_followsAfterAnEmptyLine() {
        val lines = lines()

        assertEquals("", lines[3])
        assertEquals("Od;Do;Prodajno mjesto;Broj prodaja;Broj povrata;Promet;Povrati;Valuta", lines[4])
        assertEquals("2026-11-23;2026-11-29;\"Konzum; Ilica\";1;0;12,50;0,00;EUR", lines[5])
    }

    @Test
    fun totalLine_usesTheReportTotalsAndNotTheSumOfAllTransactions() {
        assertEquals("Ukupno;;;1;0;12,50;0,00;EUR", lines().last())
    }

    @Test
    fun fullCardNumber_neverReachesTheFile() {
        val report = TestReports.weekly(listOf(TestReports.approved(maskedPan = "4111111111111111")))

        val content = lines(report).joinToString("\n")

        assertTrue(content.contains("411111******1111"))
        assertFalse(content.contains("4111111111111111"))
    }

    @Test
    fun emptyReport_stillHasBothHeadersAndTheTotalLine() {
        val lines = lines(TestReports.weekly(transactions = emptyList()))

        assertEquals(5, lines.size)
        assertEquals("Ukupno;;;1;0;12,50;0,00;EUR", lines.last())
    }

    @Test
    fun export_leavesTheStreamOpenForTheCaller() {
        var closed = false
        val output = object : ByteArrayOutputStream() {
            override fun close() {
                closed = true
            }
        }

        CsvReportFormat().export(TestReports.weekly(), output)

        assertFalse(closed)
        assertTrue(output.size() > 0)
    }
}
