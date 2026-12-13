package com.example.paypulse.data.remote.mapper

import com.example.paypulse.data.remote.createApiJson
import com.example.paypulse.data.remote.dto.DashboardSummaryDto
import com.example.paypulse.domain.dashboard.DashboardSummary
import org.junit.Assert.assertEquals
import org.junit.Test

private const val SUMMARY = """
    {"totalAmount":30.00,"previousTotalAmount":0,"totalCount":2,"declinedCount":0,
    "trend":{"unit":"DAY","points":[]},"byCardBrand":[],"byAcquirer":[],
    "latestTransactions":[
      {"id":42,"cardBrand":"VISA","maskedPan":"411111******4821","outletName":"PM Ilica 12",
       "transactionAt":"2026-10-24T12:32:07Z","amount":20.00,"status":"APPROVED"},
      {"cardBrand":"MASTERCARD","maskedPan":null,"outletName":"PM Avenue Mall",
       "transactionAt":"2026-10-24T12:30:00Z","amount":10.00,"status":"DECLINED"}
    ]}
"""

class DashboardSummaryMapperTest {

    private val json = createApiJson()

    private fun mapped(body: String): DashboardSummary =
        json.decodeFromString<DashboardSummaryDto>(body).toDashboardSummary()

    @Test
    fun latestTransactionsKeepTheTransactionIdAndAllowAMissingOne() {
        val latest = mapped(SUMMARY).latestTransactions

        assertEquals(listOf(42L, null), latest.map { it.id })
    }
}
