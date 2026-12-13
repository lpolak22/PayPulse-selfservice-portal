package com.example.paypulse.core.report

import java.time.LocalDate

data class ReportPeriod(val from: LocalDate, val to: LocalDate) {
    init {
        require(!to.isBefore(from)) { "Report period ends before it starts: $from - $to" }
    }
}
