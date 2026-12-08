package com.example.paypulse.data.report

import com.example.paypulse.core.report.Report
import com.example.paypulse.core.report.ReportFilter
import com.example.paypulse.core.report.ReportMerchant
import com.example.paypulse.core.report.ReportOutlet

internal fun Report.renamedFor(filter: ReportFilter, merchant: ReportMerchant, outlets: List<ReportOutlet>): Report {
    val firstOutlet = outlets.first()
    val headerOutlets = if (filter.allOutlets) emptyList() else outlets
    return copy(
        header = header.copy(type = filter.type, period = filter.period, merchant = merchant, outlets = headerOutlets),
        rows = rows.map { it.copy(period = filter.period, outlet = firstOutlet) },
        transactions = transactions.spreadOver(filter.period).map { it.copy(outletName = firstOutlet.name) }
    )
}
