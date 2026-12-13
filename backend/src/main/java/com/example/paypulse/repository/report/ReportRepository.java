package com.example.paypulse.repository.report;

import com.example.paypulse.repository.transaction.TransactionRow;

import java.util.List;

public interface ReportRepository {

    List<ReportRowData> findRows(ReportQuery query);

    long countTransactions(ReportQuery query);

    List<TransactionRow> findTransactionPage(ReportQuery query);

    List<TransactionRow> findTransactionsAfter(ReportQuery query, Long afterId);
}
