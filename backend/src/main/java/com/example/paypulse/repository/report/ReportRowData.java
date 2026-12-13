package com.example.paypulse.repository.report;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReportRowData(
        LocalDate periodStart,
        long outletId,
        String outletName,
        long transactionCount,
        BigDecimal gross,
        long refundCount,
        BigDecimal refunds
) {
}
