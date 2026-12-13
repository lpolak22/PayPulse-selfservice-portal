package com.example.paypulse.core.report

data class ReportFilter(
    val type: ReportType,
    val period: ReportPeriod,
    val merchantId: Long,
    val outletIds: Set<Long> = emptySet()
) {
    val allOutlets: Boolean
        get() = outletIds.isEmpty()
}
