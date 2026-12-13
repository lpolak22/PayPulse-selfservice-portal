package com.example.paypulse.domain.report

import com.example.paypulse.core.report.ReportFilter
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
    val outletName: String?,
    val formatId: String? = null,
    val merchantId: Long? = null,
    val outletIds: Set<Long> = emptySet()
) {
    fun toFilter(): ReportFilter? = merchantId?.let {
        ReportFilter(type = type, period = period, merchantId = it, outletIds = outletIds)
    }
}

data class StoredReport(
    val id: String,
    val details: ReportFileDetails,
    val sizeBytes: Long,
    val createdAt: Instant
)
