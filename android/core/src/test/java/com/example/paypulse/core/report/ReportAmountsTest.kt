package com.example.paypulse.core.report

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class ReportAmountsTest {

    @Test
    fun net_isGrossMinusRefunds() {
        val amounts = ReportAmounts(saleCount = 3, refundCount = 1, gross = BigDecimal("100.00"), refunds = BigDecimal("12.50"))

        assertEquals(BigDecimal("87.50"), amounts.net)
    }

    @Test
    fun noRefunds_leaveNetEqualToGross() {
        val amounts = ReportAmounts(saleCount = 1, refundCount = 0, gross = BigDecimal("20.00"), refunds = BigDecimal("0.00"))

        assertEquals(BigDecimal("20.00"), amounts.net)
    }
}
