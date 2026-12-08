package com.example.paypulse.report.pdf

import com.example.paypulse.core.report.ReportOutlet
import com.example.paypulse.core.report.ReportPeriod
import com.example.paypulse.core.report.ReportType
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val VISIBLE_CARD_DIGITS = 4
private const val MASKED_CARD_PREFIX = "**** "
private const val VISIBLE_OUTLETS = 3

internal object PdfText {
    private val croatian: Locale = Locale.forLanguageTag("hr-HR")
    private val zagreb: ZoneId = ZoneId.of("Europe/Zagreb")
    private val dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy.", croatian)
    private val dateTimeFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm", croatian).withZone(zagreb)

    fun amount(value: BigDecimal, currency: String): String =
        "${DecimalFormat("#,##0.00", amountSymbols()).format(value)} $currency"

    fun count(value: Int): String = NumberFormat.getIntegerInstance(croatian).format(value)

    fun date(value: LocalDate): String = dateFormat.format(value)

    fun dateTime(value: Instant): String = dateTimeFormat.format(value)

    fun period(value: ReportPeriod): String =
        if (value.from == value.to) date(value.from) else "${date(value.from)} – ${date(value.to)}"

    fun outlets(outlets: List<ReportOutlet>): String {
        if (outlets.isEmpty()) return "Sva prodajna mjesta"
        val shown = outlets.take(VISIBLE_OUTLETS).joinToString { it.name }
        val hidden = outlets.size - VISIBLE_OUTLETS
        return if (hidden > 0) "$shown i još ${count(hidden)}" else shown
    }

    fun reportType(type: ReportType): String = when (type) {
        ReportType.DAILY -> "Dnevni"
        ReportType.WEEKLY -> "Tjedni"
        ReportType.MONTHLY -> "Mjesečni"
    }

    fun transactionType(type: String): String = when (type) {
        "SALE" -> "Prodaja"
        "SALE_WITH_INSTALLMENTS" -> "Prodaja na rate"
        "REFUND" -> "Povrat"
        "STORNO" -> "Storno"
        "TECHNICAL_REVERSAL" -> "Tehnički storno"
        else -> type
    }

    fun status(status: String): String = when (status) {
        "APPROVED" -> "Odobreno"
        "DECLINED" -> "Odbijeno"
        "REFUNDED" -> "Vraćeno"
        "CANCELLED" -> "Poništeno"
        else -> status
    }

    fun card(brand: String, maskedPan: String?): String {
        val lastDigits = maskedPan?.trim()?.takeLast(VISIBLE_CARD_DIGITS)
            ?.takeIf { it.length == VISIBLE_CARD_DIGITS && it.all(Char::isDigit) }
        return listOfNotNull(brand.takeIf { it.isNotBlank() }, lastDigits?.let { MASKED_CARD_PREFIX + it })
            .joinToString(" ")
            .ifEmpty { "–" }
    }

    private fun amountSymbols(): DecimalFormatSymbols = DecimalFormatSymbols(croatian).apply { minusSign = '-' }
}
