package com.example.paypulse.core.report

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ReportPeriodTest {

    @Test
    fun aSingleDay_isAValidPeriod() {
        val day = LocalDate.of(2026, 12, 1)
        assertEquals(day, ReportPeriod(day, day).to)
    }

    @Test(expected = IllegalArgumentException::class)
    fun anEndBeforeTheStart_isRejected() {
        ReportPeriod(LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 1))
    }
}
