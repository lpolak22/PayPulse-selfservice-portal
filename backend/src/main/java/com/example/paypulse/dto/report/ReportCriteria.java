package com.example.paypulse.dto.report;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public record ReportCriteria(Long merchantId, List<Long> outletIds, ReportType type, LocalDate from, LocalDate to) {

    public ReportCriteria {
        outletIds = outletIds == null ? List.of() : outletIds.stream().filter(Objects::nonNull).distinct().toList();
    }
}
