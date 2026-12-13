package com.example.paypulse.domain.report

interface ReportDownloads {
    val isAvailable: Boolean

    suspend fun save(report: StoredReport): ReportSaveResult
}
