package com.example.paypulse.report.pdf

import kotlin.math.floor

internal object PdfLayout {
    const val PAGE_WIDTH = 595
    const val PAGE_HEIGHT = 842
    const val MARGIN = 40f
    const val CONTENT_WIDTH = PAGE_WIDTH - 2 * MARGIN
    const val TITLE_HEIGHT = 30f
    const val LINE_HEIGHT = 14f
    const val SECTION_GAP = 14f
    const val TABLE_HEADER_HEIGHT = 20f
    const val ROW_HEIGHT = 16f
    const val FOOTER_HEIGHT = 20f
    const val FOOTER_GAP = 8f
    const val LABEL_WIDTH = 110f
    const val CELL_PADDING = 3f

    fun summaryHeight(headerLines: Int, totalLines: Int): Float =
        TITLE_HEIGHT + headerLines * LINE_HEIGHT + SECTION_GAP + LINE_HEIGHT + totalLines * LINE_HEIGHT + SECTION_GAP

    fun rowsPerPage(summaryHeight: Float = 0f): Int {
        val tableSpace = PAGE_HEIGHT - 2 * MARGIN - FOOTER_HEIGHT - FOOTER_GAP - summaryHeight - TABLE_HEADER_HEIGHT
        return floor(tableSpace / ROW_HEIGHT).toInt().coerceAtLeast(1)
    }
}
