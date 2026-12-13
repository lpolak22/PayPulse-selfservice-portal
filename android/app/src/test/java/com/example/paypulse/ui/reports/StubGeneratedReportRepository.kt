package com.example.paypulse.ui.reports

import com.example.paypulse.domain.report.GeneratedReportRepository
import com.example.paypulse.domain.report.ReportFileDetails
import com.example.paypulse.domain.report.StoredReport
import java.io.IOException
import java.time.Instant

class StubGeneratedReportRepository : GeneratedReportRepository {

    val stored = mutableListOf<StoredReport>()
    val savedBytes = mutableListOf<ByteArray>()
    var saveFailure: IOException? = null

    override suspend fun save(details: ReportFileDetails, bytes: ByteArray): StoredReport {
        saveFailure?.let { throw it }
        savedBytes += bytes
        return add(details, bytes.size.toLong())
    }

    override suspend fun find(id: String): StoredReport? = stored.find { it.id == id }

    override suspend fun list(): List<StoredReport> = stored.sortedByDescending { it.createdAt }

    fun add(details: ReportFileDetails, sizeBytes: Long = 10): StoredReport {
        val number = stored.size + 1L
        return StoredReport("stored-$number", details, sizeBytes, FIRST_CREATED_AT.plusSeconds(number)).also { stored += it }
    }

    private companion object {
        val FIRST_CREATED_AT: Instant = Instant.parse("2026-12-08T15:00:00Z")
    }
}
