package com.example.paypulse.ui.reports

import com.example.paypulse.domain.report.StoredReport

fun StoredReport.toItem(): GeneratedReportItem = GeneratedReportItem(
    id = id,
    formatLabel = details.formatLabel,
    type = details.type,
    period = details.period,
    merchantName = details.merchantName,
    outletName = details.outletName,
    sizeBytes = sizeBytes
)
