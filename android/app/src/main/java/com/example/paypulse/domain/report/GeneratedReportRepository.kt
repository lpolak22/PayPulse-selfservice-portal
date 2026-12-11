package com.example.paypulse.domain.report

interface GeneratedReportRepository {
    suspend fun save(details: ReportFileDetails, bytes: ByteArray): StoredReport

    suspend fun find(id: String): StoredReport?

    suspend fun list(): List<StoredReport>
}
