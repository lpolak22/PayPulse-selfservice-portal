package com.example.paypulse.data.report

import com.example.paypulse.core.report.ReportPeriod
import com.example.paypulse.core.report.ReportTransaction
import com.example.paypulse.domain.dashboard.DashboardPeriod
import java.time.Instant
import java.time.LocalDate
import java.time.temporal.ChronoUnit

internal fun List<ReportTransaction>.spreadOver(period: ReportPeriod): List<ReportTransaction> {
    val lastDayOffset = ChronoUnit.DAYS.between(period.from, period.to)
    val lastIndex = (size - 1).coerceAtLeast(1)
    return mapIndexed { index, transaction ->
        val day = period.from.plusDays(lastDayOffset * index / lastIndex)
        transaction.copy(transactionAt = transaction.transactionAt.movedTo(day))
    }
}

private fun Instant.movedTo(day: LocalDate): Instant {
    val timeOfDay = atZone(DashboardPeriod.ZONE).toLocalTime()
    return timeOfDay.atDate(day).atZone(DashboardPeriod.ZONE).toInstant()
}
