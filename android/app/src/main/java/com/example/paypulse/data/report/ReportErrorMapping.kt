package com.example.paypulse.data.report

import com.example.paypulse.domain.merchant.MerchantDetailsError
import com.example.paypulse.domain.outlet.OutletError
import com.example.paypulse.domain.report.ReportError

internal fun MerchantDetailsError.toReportError(): ReportError = when (this) {
    MerchantDetailsError.NOT_FOUND -> ReportError.NOT_FOUND
    MerchantDetailsError.NETWORK -> ReportError.NETWORK
    MerchantDetailsError.UNKNOWN -> ReportError.UNKNOWN
}

internal fun OutletError.toReportError(): ReportError = when (this) {
    OutletError.MERCHANT_NOT_FOUND -> ReportError.NOT_FOUND
    OutletError.NETWORK -> ReportError.NETWORK
    OutletError.UNKNOWN -> ReportError.UNKNOWN
}
