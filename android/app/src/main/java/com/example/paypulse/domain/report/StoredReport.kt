package com.example.paypulse.domain.report

import com.example.paypulse.core.report.ReportPeriod
import com.example.paypulse.core.report.ReportType
import java.time.Instant

data class ReportFileDetails(
    val fileName: String,
    val mimeType: String,
    val formatLabel: String,
    val type: ReportType,
    val period: ReportPeriod,
    val merchantName: String,
    val outletName: String?
)

data class StoredReport(
    val id: String,
    val details: ReportFileDetails,
    val sizeBytes: Long,
    val createdAt: Instant
)
