package com.example.paypulse.dto.report;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReportRowResponse(
        LocalDate periodStart,
        LocalDate periodEnd,
        ReportOutletResponse outlet,
        long transactionCount,
        long refundCount,
        BigDecimal gross,
        BigDecimal refunds,
        BigDecimal net
) {
}
