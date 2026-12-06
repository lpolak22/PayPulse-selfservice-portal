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
    private const val VISIBLE_START = 6
    private const val VISIBLE_END = 4
    private const val MIN_CARD_DIGITS = 12

    fun text(value: String?): String {
        if (value == null) return ""
        if (CHARACTERS_TO_QUOTE.none { value.contains(it) }) return value
        return "\"" + value.replace("\"", "\"\"") + "\""
    }

    fun amount(value: BigDecimal): String =
        value.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',')

    fun count(value: Int): String = value.toString()

    fun cardNumber(value: String?): String? {
        if (value == null || value.contains('*')) return value
        val digits = value.filter(Char::isDigit)
        if (digits.length < MIN_CARD_DIGITS) return value
        val hidden = "*".repeat(digits.length - VISIBLE_START - VISIBLE_END)
        return digits.take(VISIBLE_START) + hidden + digits.takeLast(VISIBLE_END)
    }

    fun date(value: LocalDate): String = DATE.format(value)

    fun dateTime(value: Instant): String = DATE_TIME.format(value.atZone(ZONE))

    fun line(values: List<String>): String = values.joinToString(SEPARATOR)
}
