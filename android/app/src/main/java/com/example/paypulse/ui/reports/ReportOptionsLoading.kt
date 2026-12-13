package com.example.paypulse.ui.reports

import com.example.paypulse.domain.merchant.Merchant
import com.example.paypulse.domain.merchant.MerchantQuery
import com.example.paypulse.domain.merchant.MerchantRepository
import com.example.paypulse.domain.merchant.MerchantResult
import com.example.paypulse.domain.outlet.Outlet
import com.example.paypulse.domain.outlet.OutletQuery
import com.example.paypulse.domain.outlet.OutletRepository
import com.example.paypulse.domain.outlet.OutletResult

private const val ALL_OPTIONS_PAGE_SIZE = 100

suspend fun MerchantRepository.loadAllReportOptions(): ReportOptions = loadAllPages { page ->
    when (val result = search(MerchantQuery(page = page, pageSize = ALL_OPTIONS_PAGE_SIZE))) {
        is MerchantResult.Success -> OptionsPage(result.page.items.map { it.toReportOption() }, result.page.hasMore)
        is MerchantResult.Failure -> null
    }
}

suspend fun OutletRepository.loadAllReportOptions(merchantId: Long): ReportOptions = loadAllPages { page ->
    val query = OutletQuery(merchantId = merchantId, page = page, pageSize = ALL_OPTIONS_PAGE_SIZE)
    when (val result = search(query)) {
        is OutletResult.Success -> OptionsPage(result.page.items.map { it.toReportOption() }, result.page.hasMore)
        is OutletResult.Failure -> null
    }
}

private class OptionsPage(val options: List<ReportFilterOption>, val hasMore: Boolean)

private suspend fun loadAllPages(fetchPage: suspend (page: Int) -> OptionsPage?): ReportOptions {
    val options = mutableListOf<ReportFilterOption>()
    var page = 0
    do {
        val loaded = fetchPage(page) ?: return ReportOptions.Failed
        options += loaded.options
        page++
    } while (loaded.hasMore)
    return ReportOptions.Loaded(options.distinctBy { it.id })
}

private fun Merchant.toReportOption() = ReportFilterOption(id = id, name = name)

private fun Outlet.toReportOption() = ReportFilterOption(id = id, name = name)
