package com.example.paypulse.repository.report;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

public record ReportQuery(
        long organisationId,
        long merchantId,
        List<Long> outletIds,
        String unit,
        ZoneId zone,
        Instant start,
        Instant end,
        int limit,
        long offset
) {

    public ReportQuery {
        outletIds = outletIds == null ? List.of() : outletIds.stream().distinct().toList();
    }
}
