package com.example.paypulse.domain.report

import com.example.paypulse.core.report.Report
import com.example.paypulse.core.report.ReportFormat

class GeneratedReport(
    val report: Report,
    val format: ReportFormat,
    val fileName: String,
    val bytes: ByteArray
)
