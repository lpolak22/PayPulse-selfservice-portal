package com.example.paypulse.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ReportHeaderDto(
    val type: String,
    val merchant: ReportMerchantDto,
    val period: ReportPeriodDto,
    val outlets: List<ReportOutletDto> = emptyList(),
    val currency: String? = null,
    val generatedAt: String
)
