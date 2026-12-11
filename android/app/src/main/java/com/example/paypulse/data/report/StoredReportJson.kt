package com.example.paypulse.data.report

import com.example.paypulse.core.report.ReportPeriod
import com.example.paypulse.core.report.ReportType
import com.example.paypulse.domain.report.ReportFileDetails
import com.example.paypulse.domain.report.StoredReport
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.LocalDate

@Serializable
internal data class StoredReportJson(
    val id: String,
    val fileName: String,
    val mimeType: String,
    val formatLabel: String,
    val type: String,
    val from: String,
    val to: String,
    val merchantName: String,
    val outletName: String? = null,
    val sizeBytes: Long,
    val createdAt: String,
    val formatId: String? = null,
    val merchantId: Long? = null,
    val outletIds: Set<Long> = emptySet()
) {
    fun toStoredReport(): StoredReport? = runCatching {
        StoredReport(
            id = id,
            details = ReportFileDetails(
                fileName = fileName,
                mimeType = mimeType,
                formatLabel = formatLabel,
                type = ReportType.valueOf(type),
                period = ReportPeriod(LocalDate.parse(from), LocalDate.parse(to)),
                merchantName = merchantName,
                outletName = outletName,
                formatId = formatId,
                merchantId = merchantId,
                outletIds = outletIds
            ),
            sizeBytes = sizeBytes,
            createdAt = Instant.parse(createdAt)
        )
    }.getOrNull()

    companion object {
        fun from(report: StoredReport): StoredReportJson = with(report.details) {
            StoredReportJson(
                id = report.id,
                fileName = fileName,
                mimeType = mimeType,
                formatLabel = formatLabel,
                type = type.name,
                from = period.from.toString(),
                to = period.to.toString(),
                merchantName = merchantName,
                outletName = outletName,
                sizeBytes = report.sizeBytes,
                createdAt = report.createdAt.toString(),
                formatId = formatId,
                merchantId = merchantId,
                outletIds = outletIds
            )
        }
    }
}
