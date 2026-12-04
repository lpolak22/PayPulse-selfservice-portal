package com.example.paypulse.service;

import com.example.paypulse.repository.report.ReportRules;

import java.time.Instant;
import java.time.LocalDate;

public record ReportPeriod(LocalDate from, LocalDate to) {

    public Instant start() {
        return from.atStartOfDay(ReportRules.ZONE).toInstant();
    }

    public Instant end() {
        return to.plusDays(1).atStartOfDay(ReportRules.ZONE).toInstant();
    }
}
