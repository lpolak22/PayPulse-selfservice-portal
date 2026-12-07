package com.example.paypulse.data.report

import com.example.paypulse.core.report.ReportFilter
import com.example.paypulse.core.report.ReportMerchant
import com.example.paypulse.core.report.ReportOutlet
import com.example.paypulse.domain.merchant.MerchantDetailsResult
import com.example.paypulse.domain.merchant.MerchantRepository
import com.example.paypulse.domain.outlet.OutletQuery
import com.example.paypulse.domain.outlet.OutletRepository
import com.example.paypulse.domain.outlet.OutletResult
import com.example.paypulse.domain.report.ReportRepository
import com.example.paypulse.domain.report.ReportResult
import com.example.paypulse.report.fake.SampleReport
import kotlinx.coroutines.delay

private const val FAKE_NETWORK_DELAY_MS = 800L
private const val OUTLETS_PAGE_SIZE = 100

class FakeReportRepository(
    private val merchantRepository: MerchantRepository,
    private val outletRepository: OutletRepository
) : ReportRepository {

    override suspend fun load(filter: ReportFilter): ReportResult {
        delay(FAKE_NETWORK_DELAY_MS)
        val merchant = merchant(filter.merchantId) ?: return ReportResult.Failed
        val outlets = outlets(filter) ?: return ReportResult.Failed
        if (outlets.isEmpty()) return ReportResult.NoData
        return ReportResult.Success(SampleReport.weekly.renamedFor(filter, merchant, outlets))
    }

    private suspend fun merchant(id: Long): ReportMerchant? =
        when (val result = merchantRepository.details(id)) {
            is MerchantDetailsResult.Success -> ReportMerchant(id = id, name = result.details.name)
            is MerchantDetailsResult.Failure -> null
        }

    private suspend fun outlets(filter: ReportFilter): List<ReportOutlet>? {
        val query = OutletQuery(merchantId = filter.merchantId, pageSize = OUTLETS_PAGE_SIZE)
        return when (val result = outletRepository.search(query)) {
            is OutletResult.Success -> result.page.items
                .filter { filter.allOutlets || it.id in filter.outletIds }
                .map { ReportOutlet(id = it.id, name = it.name) }
            is OutletResult.Failure -> null
        }
    }
}
