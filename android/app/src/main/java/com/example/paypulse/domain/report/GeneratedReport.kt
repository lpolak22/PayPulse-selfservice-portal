package com.example.paypulse.domain.report

import com.example.paypulse.core.report.Report

class GeneratedReport(
    val id: String,
    val report: Report,
    val formatId: String,
    val fileName: String,
    val bytes: ByteArray
) {
    val sizeBytes: Long
        get() = bytes.size.toLong()
}
