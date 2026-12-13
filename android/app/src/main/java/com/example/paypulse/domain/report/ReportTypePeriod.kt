package com.example.paypulse.domain.report

import com.example.paypulse.core.report.ReportPeriod
import com.example.paypulse.core.report.ReportType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

private const val DAYS_AFTER_MONDAY = 6L

fun ReportType.periodContaining(date: LocalDate): ReportPeriod = when (this) {
    ReportType.DAILY -> ReportPeriod(from = date, to = date)
    ReportType.WEEKLY -> weekContaining(date)
    ReportType.MONTHLY -> ReportPeriod(from = date.withDayOfMonth(1), to = date.with(TemporalAdjusters.lastDayOfMonth()))
}

private fun weekContaining(date: LocalDate): ReportPeriod {
    val monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    return ReportPeriod(from = monday, to = monday.plusDays(DAYS_AFTER_MONDAY))
}
