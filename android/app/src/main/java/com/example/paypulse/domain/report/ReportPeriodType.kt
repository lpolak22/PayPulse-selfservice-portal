package com.example.paypulse.domain.report

import com.example.paypulse.domain.dashboard.DateRange
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

private const val DAYS_AFTER_MONDAY = 6L

enum class ReportPeriodType {
    DAILY,
    WEEKLY,
    MONTHLY;

    fun rangeContaining(date: LocalDate): DateRange = when (this) {
        DAILY -> DateRange(from = date, to = date)
        WEEKLY -> weekContaining(date)
        MONTHLY -> DateRange(from = date.withDayOfMonth(1), to = date.with(TemporalAdjusters.lastDayOfMonth()))
    }

    private fun weekContaining(date: LocalDate): DateRange {
        val monday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        return DateRange(from = monday, to = monday.plusDays(DAYS_AFTER_MONDAY))
    }
}
