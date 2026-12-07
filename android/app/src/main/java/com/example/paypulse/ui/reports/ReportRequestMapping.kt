package com.example.paypulse.ui.reports

import com.example.paypulse.core.report.ReportFilter
import com.example.paypulse.domain.report.GeneratedReport

fun ReportRequest.toFilter(): ReportFilter = ReportFilter(
    type = type,
    period = period,
    merchantId = merchant.id,
    outletIds = setOfNotNull(outlet?.id)
)

fun ReportRequest.toItem(generated: GeneratedReport): GeneratedReportItem = GeneratedReportItem(
    id = generated.id,
    formatLabel = format.label,
    type = type,
    period = period,
    merchantName = merchant.name,
    outletName = outlet?.name,
    sizeBytes = generated.sizeBytes
)
