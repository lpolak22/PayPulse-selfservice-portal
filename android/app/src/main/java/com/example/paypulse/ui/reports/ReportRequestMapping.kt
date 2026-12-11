package com.example.paypulse.ui.reports

import com.example.paypulse.core.report.ReportFilter
import com.example.paypulse.domain.report.GeneratedReport
import com.example.paypulse.domain.report.ReportFileDetails

fun ReportRequest.toFilter(): ReportFilter = ReportFilter(
    type = type,
    period = period,
    merchantId = merchant.id,
    outletIds = setOfNotNull(outlet?.id)
)

fun ReportRequest.toFileDetails(generated: GeneratedReport): ReportFileDetails = ReportFileDetails(
    fileName = generated.fileName,
    mimeType = generated.format.mimeType,
    formatLabel = format.label,
    type = type,
    period = period,
    merchantName = merchant.name,
    outletName = outlet?.name,
    formatId = format.id,
    merchantId = merchant.id,
    outletIds = toFilter().outletIds
)
