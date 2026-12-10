package com.example.paypulse.report.pdf

import android.graphics.Canvas
import android.graphics.Paint
import com.example.paypulse.core.report.ReportTransaction
import com.example.paypulse.report.pdf.PdfLayout.CELL_PADDING
import com.example.paypulse.report.pdf.PdfLayout.CONTENT_WIDTH
import com.example.paypulse.report.pdf.PdfLayout.MARGIN
import com.example.paypulse.report.pdf.PdfLayout.ROW_HEIGHT
import com.example.paypulse.report.pdf.PdfLayout.TABLE_HEADER_HEIGHT

internal class PdfTablePainter(private val paints: PdfPaints) {

    fun drawHeader(canvas: Canvas, top: Float): Float {
        canvas.drawRect(MARGIN, top, MARGIN + CONTENT_WIDTH, top + TABLE_HEADER_HEIGHT, paints.headerFill)
        drawCells(canvas, PdfTable.columns.map { it.title }, top, TABLE_HEADER_HEIGHT, paints.tableHeader)
        return top + TABLE_HEADER_HEIGHT
    }

    fun drawRows(canvas: Canvas, transactions: List<ReportTransaction>, rows: IntRange, top: Float) {
        if (transactions.isEmpty()) {
            canvas.drawTextInBox(PdfTable.EMPTY_MESSAGE, MARGIN + CELL_PADDING, top, CONTENT_WIDTH, ROW_HEIGHT, paints.cell)
            return
        }
        rows.forEachIndexed { index, row ->
            val rowTop = top + index * ROW_HEIGHT
            if (index % 2 == 1) {
                canvas.drawRect(MARGIN, rowTop, MARGIN + CONTENT_WIDTH, rowTop + ROW_HEIGHT, paints.stripeFill)
            }
            drawCells(canvas, PdfTable.cells(transactions[row]), rowTop, ROW_HEIGHT, paints.cell)
        }
        val bottom = top + rows.count() * ROW_HEIGHT
        canvas.drawLine(MARGIN, bottom, MARGIN + CONTENT_WIDTH, bottom, paints.rule)
    }

    private fun drawCells(canvas: Canvas, values: List<String>, top: Float, height: Float, paint: Paint) {
        var left = MARGIN
        PdfTable.columns.zip(values).forEach { (column, value) ->
            val width = column.width - 2 * CELL_PADDING
            canvas.drawTextInBox(value, left + CELL_PADDING, top, width, height, paint, column.alignRight)
            left += column.width
        }
    }
}
