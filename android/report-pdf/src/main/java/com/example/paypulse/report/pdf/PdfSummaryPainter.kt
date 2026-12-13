package com.example.paypulse.report.pdf

import android.graphics.Canvas
import com.example.paypulse.report.pdf.PdfLayout.CONTENT_WIDTH
import com.example.paypulse.report.pdf.PdfLayout.LABEL_WIDTH
import com.example.paypulse.report.pdf.PdfLayout.LINE_HEIGHT
import com.example.paypulse.report.pdf.PdfLayout.MARGIN
import com.example.paypulse.report.pdf.PdfLayout.SECTION_GAP
import com.example.paypulse.report.pdf.PdfLayout.TITLE_HEIGHT

internal class PdfSummaryPainter(private val paints: PdfPaints) {

    fun draw(canvas: Canvas, statement: PdfStatement, top: Float): Float {
        canvas.drawTextInBox(statement.title, MARGIN, top, CONTENT_WIDTH, TITLE_HEIGHT, paints.title)
        val totalsTop = drawLines(canvas, statement.headerLines, top + TITLE_HEIGHT) + SECTION_GAP
        canvas.drawTextInBox(statement.totalsTitle, MARGIN, totalsTop, CONTENT_WIDTH, LINE_HEIGHT, paints.sectionTitle)
        return drawLines(canvas, statement.totalLines, totalsTop + LINE_HEIGHT) + SECTION_GAP
    }

    private fun drawLines(canvas: Canvas, lines: List<PdfLine>, top: Float): Float {
        lines.forEachIndexed { index, line ->
            val lineTop = top + index * LINE_HEIGHT
            canvas.drawTextInBox(line.label, MARGIN, lineTop, LABEL_WIDTH, LINE_HEIGHT, paints.label)
            canvas.drawTextInBox(line.value, MARGIN + LABEL_WIDTH, lineTop, CONTENT_WIDTH - LABEL_WIDTH, LINE_HEIGHT, paints.value)
        }
        return top + lines.size * LINE_HEIGHT
    }
}
