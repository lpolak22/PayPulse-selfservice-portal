package com.example.paypulse.ui.reports

import com.example.paypulse.domain.dashboard.DateRange
import com.example.paypulse.domain.report.ReportPeriodType

data class ReportFilterOption(val id: Long, val name: String)

data class ReportFormatOption(val id: String, val label: String)

data class GeneratedReportItem(
    val id: String,
    val formatLabel: String,
    val type: ReportPeriodType,
    val period: DateRange,
    val merchantName: String,
    val outletName: String?,
    val sizeBytes: Long
)

data class ReportRequest(
    val merchant: ReportFilterOption,
    val outlet: ReportFilterOption?,
    val type: ReportPeriodType,
    val period: DateRange,
    val format: ReportFormatOption
)
