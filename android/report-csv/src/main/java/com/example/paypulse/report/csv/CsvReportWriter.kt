package com.example.paypulse.report.csv

import com.example.paypulse.core.report.Report
import java.io.OutputStream

internal object CsvReportWriter {
    private val BOM = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())
    private const val NEW_LINE = "\r\n"

    fun write(report: Report, output: OutputStream) {
        output.write(BOM)
        val writer = output.writer(Charsets.UTF_8)
        lines(report).forEach { line ->
            writer.write(line)
            writer.write(NEW_LINE)
        }
        writer.flush()
    }

    private fun lines(report: Report): List<String> =
        tableLines(CsvTables.transactions(report)) + "" + tableLines(CsvTables.summary(report))

    private fun tableLines(table: CsvTable): List<String> =
        (listOf(table.header) + table.rows).map { cells -> CsvValues.line(cells.map(CsvValues::text)) }
}
