package com.example.paypulse.ui.reports

import com.example.paypulse.domain.report.ReportPeriodType
import java.time.LocalDate

object ReportsSampleData {
    val merchants = listOf(
        ReportFilterOption(id = 1, name = "Trgovina Kvadrat d.o.o."),
        ReportFilterOption(id = 2, name = "Zagreb Retail Group d.o.o.")
    )

    val outlets: Map<Long, List<ReportFilterOption>> = mapOf(
        1L to listOf(
            ReportFilterOption(id = 11, name = "PM Ilica 12"),
            ReportFilterOption(id = 12, name = "PM Savska 5")
        ),
        2L to listOf(
            ReportFilterOption(id = 21, name = "Kavana Jelačić"),
            ReportFilterOption(id = 22, name = "Pekara Kruh i Sol")
        )
    )

    val formats = listOf(
        ReportFormatOption(id = "csv", label = "CSV"),
        ReportFormatOption(id = "pdf", label = "PDF")
    )

    fun reports(today: LocalDate): List<GeneratedReportItem> = listOf(
        report("3", "PDF", ReportPeriodType.MONTHLY, today.minusMonths(1), "Zagreb Retail Group d.o.o.", null, 184_320),
        report("2", "CSV", ReportPeriodType.WEEKLY, today.minusWeeks(1), "Trgovina Kvadrat d.o.o.", null, 12_412),
        report("1", "CSV", ReportPeriodType.DAILY, today.minusDays(1), "Trgovina Kvadrat d.o.o.", "PM Ilica 12", 845)
    )

    private fun report(
        id: String,
        formatLabel: String,
        type: ReportPeriodType,
        date: LocalDate,
        merchantName: String,
        outletName: String?,
        sizeBytes: Long
    ) = GeneratedReportItem(
        id = id,
        formatLabel = formatLabel,
        type = type,
        period = type.rangeContaining(date),
        merchantName = merchantName,
        outletName = outletName,
        sizeBytes = sizeBytes
    )
}
