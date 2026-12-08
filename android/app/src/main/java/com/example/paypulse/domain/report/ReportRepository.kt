package com.example.paypulse.domain.report

import com.example.paypulse.core.report.ReportFilter

interface ReportRepository {
    suspend fun load(filter: ReportFilter): ReportResult
}
