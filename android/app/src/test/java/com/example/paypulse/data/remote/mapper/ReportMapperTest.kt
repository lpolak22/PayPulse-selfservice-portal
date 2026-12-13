package com.example.paypulse.data.remote.mapper

import com.example.paypulse.core.report.ReportAmounts
import com.example.paypulse.core.report.ReportFilter
import com.example.paypulse.core.report.ReportMerchant
import com.example.paypulse.core.report.ReportOutlet
import com.example.paypulse.core.report.ReportPeriod
import com.example.paypulse.core.report.ReportType
import com.example.paypulse.data.remote.ReportApiContract
import com.example.paypulse.data.remote.createApiJson
import com.example.paypulse.data.remote.dto.ReportResponseDto
import com.example.paypulse.data.report.reportJson
import com.example.paypulse.domain.report.ReportError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate

class ReportMapperTest {

    private val period = ReportPeriod(LocalDate.parse("2026-11-02"), LocalDate.parse("2026-11-29"))
    private val allOutlets = ReportFilter(ReportType.WEEKLY, period, merchantId = 7)
    private val dto = createApiJson().decodeFromString<ReportResponseDto>(reportJson(total = 1, transactionIds = listOf(1)))

    @Test
    fun header_mapsTypeMerchantPeriodAndUtcGeneratedAt() {
        val header = dto.toReport(allOutlets, dto.transactions.items).header

        assertEquals(ReportType.WEEKLY, header.type)
        assertEquals(ReportMerchant(7, "Report merchant"), header.merchant)
        assertEquals(period, header.period)
        assertEquals(Instant.parse("2026-12-01T08:00:00Z"), header.generatedAt)
    }

    @Test
    fun allOutletsFilter_givesEmptyOutletList() {
        val header = dto.toReport(allOutlets, dto.transactions.items).header

        assertTrue(header.outlets.isEmpty())
    }

    @Test
    fun selectedOutlets_comeFromApiHeader() {
        val filter = allOutlets.copy(outletIds = setOf(1, 2))

        val header = dto.toReport(filter, dto.transactions.items).header

        assertEquals(listOf(ReportOutlet(1, "Alpha"), ReportOutlet(2, "Beta")), header.outlets)
    }

    @Test
    fun rowsAndTotals_mapCountsAndAmountsFromBackend() {
        val report = dto.toReport(allOutlets, dto.transactions.items)
        val amounts = ReportAmounts(3, 1, BigDecimal("30.00"), BigDecimal("5.00"))

        val row = report.rows.single()
        assertEquals(ReportPeriod(LocalDate.parse("2026-11-02"), LocalDate.parse("2026-11-08")), row.period)
        assertEquals(ReportOutlet(1, "Alpha"), row.outlet)
        assertEquals(amounts, row.amounts)
        assertEquals(amounts, report.totals.amounts)
        assertEquals("EUR", report.totals.currency)
    }

    @Test
    fun transaction_mapsAllFieldsAndKeepsUtcInstant() {
        val transaction = dto.toReport(allOutlets, dto.transactions.items).transactions.single()

        assertEquals(1L, transaction.id)
        assertEquals(Instant.parse("2026-11-02T09:15:00Z"), transaction.transactionAt)
        assertEquals("Alpha", transaction.outletName)
        assertEquals("T-1", transaction.terminalId)
        assertEquals("VISA", transaction.cardBrand)
        assertEquals("411111******1111", transaction.maskedPan)
        assertEquals("SALE", transaction.type)
        assertEquals("APPROVED", transaction.status)
        assertEquals(BigDecimal("10.00"), transaction.amount)
        assertEquals("EUR", transaction.currency)
        assertEquals("A1", transaction.authCode)
        assertEquals("R1", transaction.rrn)
    }

    @Test
    fun transactionWithMissingOptionalFields_mapsToEmptyOrNull() {
        val bare = dto.transactions.items.single().copy(
            outletName = null, cardBrand = null, type = null, status = null, currency = null, terminalId = null
        )

        val transaction = dto.toReport(allOutlets, listOf(bare)).transactions.single()

        assertEquals("", transaction.outletName)
        assertEquals("", transaction.cardBrand)
        assertEquals("", transaction.type)
        assertEquals("", transaction.status)
        assertEquals("", transaction.currency)
        assertNull(transaction.terminalId)
    }

    @Test
    fun errorCodes_mapToReportErrors() {
        assertEquals(ReportError.INVALID_PERIOD, reportErrorFrom(ReportApiContract.CODE_INVALID_PERIOD))
        assertEquals(ReportError.RANGE_TOO_LARGE, reportErrorFrom(ReportApiContract.CODE_RANGE_TOO_LARGE))
        assertEquals(ReportError.NOT_FOUND, reportErrorFrom(ReportApiContract.CODE_NOT_FOUND))
        assertEquals(ReportError.UNKNOWN, reportErrorFrom("BAD_REQUEST"))
        assertEquals(ReportError.UNKNOWN, reportErrorFrom(null))
    }
}
