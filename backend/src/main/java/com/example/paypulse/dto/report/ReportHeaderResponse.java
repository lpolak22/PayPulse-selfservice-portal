package com.example.paypulse.dto.report;

import java.time.Instant;
import java.util.List;

public record ReportHeaderResponse(
        ReportType type,
        ReportMerchantResponse merchant,
        ReportPeriodResponse period,
        List<ReportOutletResponse> outlets,
        String currency,
        Instant generatedAt
) {

    public ReportHeaderResponse {
        outlets = List.copyOf(outlets);
    }
}
