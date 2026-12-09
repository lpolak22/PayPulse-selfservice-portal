package com.example.paypulse.report.pdf

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfStatementTest {

    @Test
    fun header_showsMerchantPeriodAndOutlet() {
        val statement = PdfStatement(TestReports.monthly(transactionCount = 1))

        assertEquals("Mjesečni izvještaj o prometu", statement.title)
        assertEquals(
            listOf("Čokolada i žito d.o.o.", "01.11.2026. – 30.11.2026.", "Pekara Šećerić Đakovo", "01.12.2026. 09:00"),
            statement.headerLines.map { it.value }
        )
    }

    @Test
    fun totals_areTheReportTotals() {
        val statement = PdfStatement(TestReports.monthly(transactionCount = 1))

        assertEquals(
            listOf("12.345,67 EUR", "1.520", "89,10 EUR", "3"),
            statement.totalLines.map { it.value }
        )
    }

    @Test
    fun manyTransactions_fillA4PagesAndKeepEveryRow() {
        val statement = PdfStatement(TestReports.monthly(transactionCount = 250))

        assertTrue(statement.pages.size > 1)
        assertEquals((0 until 250).toList(), statement.pages.flatMap { it.rows })
        assertTrue(statement.pages[1].rows.count() > statement.pages[0].rows.count())
    }

    @Test
    fun tableColumns_fillTheA4ContentWidth() {
        assertEquals(PdfLayout.CONTENT_WIDTH, PdfTable.columns.sumOf { it.width.toDouble() }.toFloat(), 0.01f)
    }

    @Test
    fun tableCells_neverContainTheFullCardNumber() {
        val transaction = TestReports.monthly(transactionCount = 1).transactions.single()
        val cells = PdfTable.cells(transaction)

        assertEquals(listOf("02.11.2026. 10:10", "VISA **** 1111", "Prodaja", "Odobreno", "1.234,50 EUR"), cells.filterIndexed { i, _ -> i in setOf(0, 3, 4, 5, 6) })
        assertFalse(cells.any { it.contains("4111111111111111") })
    }
}
