package com.example.paypulse.report.pdf

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfPaginationTest {

    @Test
    fun noRows_stillGivesOnePage() {
        val pages = PdfPagination.pages(rowCount = 0, firstPageRows = 30, nextPageRows = 40)

        assertEquals(1, pages.size)
        assertTrue(pages.single().rows.isEmpty())
        assertEquals("Stranica 1 od 1", pages.single().footer)
    }

    @Test
    fun rowsThatFitTheFirstPage_stayOnOnePage() {
        val pages = PdfPagination.pages(rowCount = 30, firstPageRows = 30, nextPageRows = 40)

        assertEquals(listOf(0 until 30), pages.map { it.rows })
    }

    @Test
    fun moreRows_continueOnNextPagesWithoutGapsOrRepeats() {
        val pages = PdfPagination.pages(rowCount = 111, firstPageRows = 30, nextPageRows = 40)

        assertEquals(listOf(0 until 30, 30 until 70, 70 until 110, 110 until 111), pages.map { it.rows })
        assertEquals((0 until 111).toList(), pages.flatMap { it.rows })
        assertEquals(listOf("Stranica 1 od 4", "Stranica 4 od 4"), listOf(pages.first().footer, pages.last().footer))
        assertTrue(pages.first().isFirst)
    }

    @Test(expected = IllegalArgumentException::class)
    fun pagesWithoutRoomForRows_areRejected() {
        PdfPagination.pages(rowCount = 5, firstPageRows = 0, nextPageRows = 40)
    }
}
