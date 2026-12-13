package com.example.paypulse.ui.reports

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.paypulse.R
import com.example.paypulse.core.report.ReportPeriod
import com.example.paypulse.core.report.ReportType
import com.example.paypulse.ui.components.CroatianDateFormat

@StringRes
fun ReportType.label(): Int = when (this) {
    ReportType.DAILY -> R.string.reports_type_daily
    ReportType.WEEKLY -> R.string.reports_type_weekly
    ReportType.MONTHLY -> R.string.reports_type_monthly
}

@Composable
fun periodText(type: ReportType, period: ReportPeriod): String = when (type) {
    ReportType.DAILY -> CroatianDateFormat.date(period.from)
    ReportType.WEEKLY -> stringResource(
        R.string.reports_period_range,
        CroatianDateFormat.date(period.from),
        CroatianDateFormat.date(period.to)
    )
    ReportType.MONTHLY -> CroatianDateFormat.monthYear(period.from)
}

@Composable
fun typeAndPeriodText(report: GeneratedReportItem): String = stringResource(
    R.string.reports_row_type_period,
    stringResource(report.type.label()),
    periodText(report.type, report.period)
)

@Composable
fun outletText(outletName: String?): String = outletName ?: stringResource(R.string.reports_outlet_all)
