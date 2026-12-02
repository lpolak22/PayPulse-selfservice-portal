package com.example.paypulse.ui.reports

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.paypulse.R
import com.example.paypulse.domain.dashboard.DateRange
import com.example.paypulse.domain.report.ReportPeriodType
import com.example.paypulse.ui.components.CroatianDateFormat

@StringRes
fun ReportPeriodType.label(): Int = when (this) {
    ReportPeriodType.DAILY -> R.string.reports_type_daily
    ReportPeriodType.WEEKLY -> R.string.reports_type_weekly
    ReportPeriodType.MONTHLY -> R.string.reports_type_monthly
}

@Composable
fun periodText(type: ReportPeriodType, period: DateRange): String = when (type) {
    ReportPeriodType.DAILY -> CroatianDateFormat.date(period.from)
    ReportPeriodType.WEEKLY -> stringResource(
        R.string.reports_period_range,
        CroatianDateFormat.date(period.from),
        CroatianDateFormat.date(period.to)
    )
    ReportPeriodType.MONTHLY -> CroatianDateFormat.monthYear(period.from)
}

@Composable
fun outletText(outletName: String?): String = outletName ?: stringResource(R.string.reports_outlet_all)
