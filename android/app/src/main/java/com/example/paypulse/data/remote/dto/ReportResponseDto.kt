package com.example.paypulse.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ReportResponseDto(
    val header: ReportHeaderDto,
    val rows: List<ReportRowDto> = emptyList(),
    val totals: ReportTotalsDto,
    val transactions: PageResponseDto<TransactionDto>
)
