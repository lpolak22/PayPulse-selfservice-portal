package com.example.paypulse.core.report

data class Report(
    val header: ReportHeader,
    val rows: List<ReportRow>,
    val totals: ReportTotals,
    val transactions: List<ReportTransaction>
)
