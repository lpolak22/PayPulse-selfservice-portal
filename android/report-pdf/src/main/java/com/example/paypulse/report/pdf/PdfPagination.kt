package com.example.paypulse.report.pdf

internal data class PdfPage(
    val number: Int,
    val pageCount: Int,
    val rows: IntRange
) {
    val isFirst: Boolean
        get() = number == 1

    val footer: String
        get() = "Stranica $number od $pageCount"
}

internal object PdfPagination {

    fun pages(rowCount: Int, firstPageRows: Int, nextPageRows: Int): List<PdfPage> {
        require(firstPageRows > 0 && nextPageRows > 0) { "Every page needs room for at least one row" }
        val ranges = mutableListOf(0 until minOf(rowCount, firstPageRows))
        var start = ranges.first().last + 1
        while (start < rowCount) {
            val end = minOf(rowCount, start + nextPageRows)
            ranges += start until end
            start = end
        }
        return ranges.mapIndexed { index, rows -> PdfPage(index + 1, ranges.size, rows) }
    }
}
