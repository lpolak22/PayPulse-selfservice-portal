package com.example.paypulse.ui.reports

import com.example.paypulse.core.report.ReportPeriod
import com.example.paypulse.core.report.ReportType

data class ReportFilterOption(val id: Long, val name: String)

data class ReportFormatOption(val id: String, val label: String)

data class GeneratedReportItem(
    val id: String,
    val formatLabel: String,
    val type: ReportType,
    val period: ReportPeriod,
    val merchantName: String,
    val outletName: String?,
    val sizeBytes: Long
)

data class ReportRequest(
    val merchant: ReportFilterOption,
    val outlet: ReportFilterOption?,
    val type: ReportType,
    val period: ReportPeriod,
    val format: ReportFormatOption
)
