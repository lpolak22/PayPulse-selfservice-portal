package com.example.paypulse.report.pdf

import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import com.example.paypulse.report.pdf.PdfLayout.CONTENT_WIDTH
import com.example.paypulse.report.pdf.PdfLayout.FOOTER_HEIGHT
import com.example.paypulse.report.pdf.PdfLayout.MARGIN
import com.example.paypulse.report.pdf.PdfLayout.PAGE_HEIGHT
import com.example.paypulse.report.pdf.PdfLayout.PAGE_WIDTH
import java.io.OutputStream

internal class PdfStatementWriter(private val paints: PdfPaints = PdfPaints()) {
    private val summary = PdfSummaryPainter(paints)
    private val table = PdfTablePainter(paints)

    fun write(statement: PdfStatement, output: OutputStream, pages: List<PdfPage> = statement.pages) {
        val document = PdfDocument()
        try {
            pages.forEach { drawPage(document, statement, it) }
            document.writeTo(output)
        } finally {
            document.close()
        }
    }

    private fun drawPage(document: PdfDocument, statement: PdfStatement, page: PdfPage) {
        val pdfPage = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, page.number).create())
        val canvas = pdfPage.canvas
        val tableTop = if (page.isFirst) summary.draw(canvas, statement, MARGIN) else MARGIN
        val rowsTop = table.drawHeader(canvas, tableTop)
        table.drawRows(canvas, statement.report.transactions, page.rows, rowsTop)
        drawFooter(canvas, statement, page)
        document.finishPage(pdfPage)
    }

    private fun drawFooter(canvas: Canvas, statement: PdfStatement, page: PdfPage) {
        val top = PAGE_HEIGHT - MARGIN - FOOTER_HEIGHT
        val half = CONTENT_WIDTH / 2
        canvas.drawLine(MARGIN, top, MARGIN + CONTENT_WIDTH, top, paints.rule)
        canvas.drawTextInBox(statement.footerNote, MARGIN, top, half, FOOTER_HEIGHT, paints.footer)
        canvas.drawTextInBox(page.footer, MARGIN + half, top, half, FOOTER_HEIGHT, paints.footer, alignRight = true)
    }
}
