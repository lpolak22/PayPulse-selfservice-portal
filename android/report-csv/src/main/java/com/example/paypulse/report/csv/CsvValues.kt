package com.example.paypulse.report.csv

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

internal object CsvValues {
    const val SEPARATOR = ";"

    private val ZONE: ZoneId = ZoneId.of("Europe/Zagreb")
    private val DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val DATE_TIME: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    private val CHARACTERS_TO_QUOTE = listOf(SEPARATOR, "\"", "\n", "\r")

    fun text(value: String?): String {
        if (value == null) return ""
        if (CHARACTERS_TO_QUOTE.none { value.contains(it) }) return value
        return "\"" + value.replace("\"", "\"\"") + "\""
    }

    fun amount(value: BigDecimal): String =
        value.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',')

    fun count(value: Int): String = value.toString()

    fun date(value: LocalDate): String = DATE.format(value)

    fun dateTime(value: Instant): String = DATE_TIME.format(value.atZone(ZONE))

    fun line(values: List<String>): String = values.joinToString(SEPARATOR)
}
