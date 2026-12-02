package com.example.paypulse.dto.report;

import java.math.BigDecimal;

public record ReportTotalsResponse(
        long transactionCount,
        long refundCount,
        BigDecimal gross,
        BigDecimal refunds,
        BigDecimal net,
        String currency
) {
}
