package com.example.paypulse.dto.report;

import com.example.paypulse.dto.transaction.TransactionResponse;

import java.util.List;

public record ReportTransactionPageResponse(List<TransactionResponse> items, Long nextAfterId) {

    public ReportTransactionPageResponse {
        items = List.copyOf(items);
    }
}
