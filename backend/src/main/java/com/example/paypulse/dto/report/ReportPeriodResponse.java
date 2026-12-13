package com.example.paypulse.dto.report;

import java.time.LocalDate;

public record ReportPeriodResponse(LocalDate from, LocalDate to) {
}
