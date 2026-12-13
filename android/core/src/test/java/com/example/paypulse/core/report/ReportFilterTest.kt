package com.example.paypulse.core.report

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ReportFilterTest {

    private val november = ReportPeriod(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30))

    @Test
    fun noOutletsSelected_meansAllOutletsOfTheMerchant() {
        assertTrue(ReportFilter(ReportType.MONTHLY, november, merchantId = 7).allOutlets)
    }

    @Test
    fun selectedOutlets_limitTheReport() {
        assertFalse(ReportFilter(ReportType.WEEKLY, november, merchantId = 7, outletIds = setOf(3)).allOutlets)
    }
}
