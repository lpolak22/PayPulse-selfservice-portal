package com.example.paypulse.dto.report;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;

public enum ReportType {
    DAILY("day", day -> day, day -> day),
    WEEKLY("week", TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY),
            TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)),
    MONTHLY("month", TemporalAdjusters.firstDayOfMonth(), TemporalAdjusters.lastDayOfMonth());

    private final String unit;
    private final TemporalAdjuster toPeriodStart;
    private final TemporalAdjuster toPeriodEnd;

    ReportType(String unit, TemporalAdjuster toPeriodStart, TemporalAdjuster toPeriodEnd) {
        this.unit = unit;
        this.toPeriodStart = toPeriodStart;
        this.toPeriodEnd = toPeriodEnd;
    }

    public String unit() {
        return unit;
    }

    public LocalDate periodStart(LocalDate day) {
        return day.with(toPeriodStart);
    }

    public LocalDate periodEnd(LocalDate day) {
        return day.with(toPeriodEnd);
    }
}
