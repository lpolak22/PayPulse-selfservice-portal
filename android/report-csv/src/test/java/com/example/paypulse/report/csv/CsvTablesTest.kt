package com.example.paypulse.report.csv

import org.junit.Assert.assertEquals
import org.junit.Test

class CsvTablesTest {

    @Test
    fun transactions_haveOneRowPerTransactionWithElevenColumns() {
        val table = CsvTables.transactions(TestReports.weekly())

        assertEquals(11, table.header.size)
        assertEquals(2, table.rows.size)
        table.rows.forEach { assertEquals(11, it.size) }
    }

    @Test
    fun transactions_showTheCardNumberOnlyMasked() {
        val report = TestReports.weekly(listOf(TestReports.approved(maskedPan = "4111111111111111")))

        val cardNumber = CsvTables.transactions(report).rows.single()[4]

        assertEquals("411111******1111", cardNumber)
    }

    @Test
    fun summary_endsWithTheTotalRow() {
        val summary = CsvTables.summary(TestReports.weekly())

        assertEquals(listOf("Ukupno", "", "", "1", "0", "12,50", "0,00", "EUR"), summary.rows.last())
    }

    @Test
    fun firstRows_keepsTheHeaderAndCutsTheRows() {
        val table = CsvTables.transactions(TestReports.weekly()).firstRows(1)

        assertEquals(11, table.header.size)
        assertEquals(1, table.rows.size)
    }
}
