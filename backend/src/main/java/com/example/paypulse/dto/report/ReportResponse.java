package com.example.paypulse.dto.report;

import com.example.paypulse.dto.common.PageResponse;
import com.example.paypulse.dto.transaction.TransactionResponse;

import java.util.List;

public record ReportResponse(
        ReportHeaderResponse header,
        List<ReportRowResponse> rows,
        ReportTotalsResponse totals,
        PageResponse<TransactionResponse> transactions
) {

    public ReportResponse {
        rows = List.copyOf(rows);
    }
}
