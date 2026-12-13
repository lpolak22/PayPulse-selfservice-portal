package com.example.paypulse.domain.report

import com.example.paypulse.core.report.ReportHeader
import java.time.format.DateTimeFormatter
import java.util.Locale

fun ReportHeader.fileName(extension: String): String {
    val typeName = type.name.lowercase(Locale.ROOT)
    val from = DateTimeFormatter.ISO_LOCAL_DATE.format(period.from)
    val to = DateTimeFormatter.ISO_LOCAL_DATE.format(period.to)
    return "report_${typeName}_${from}_$to.$extension"
}
