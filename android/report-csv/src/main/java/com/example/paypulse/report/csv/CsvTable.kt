package com.example.paypulse.report.csv

internal data class CsvTable(
    val header: List<String>,
    val rows: List<List<String>>
) {
    fun firstRows(count: Int): CsvTable = copy(rows = rows.take(count))
}
