package com.example.paypulse.data.remote.mapper

import com.example.paypulse.data.remote.ReportApiContract
import com.example.paypulse.domain.report.ReportError

fun reportErrorFrom(code: String?): ReportError = when (code) {
    ReportApiContract.CODE_INVALID_PERIOD -> ReportError.INVALID_PERIOD
    ReportApiContract.CODE_RANGE_TOO_LARGE -> ReportError.RANGE_TOO_LARGE
    ReportApiContract.CODE_NOT_FOUND -> ReportError.NOT_FOUND
    else -> ReportError.UNKNOWN
}
