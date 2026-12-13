package com.example.paypulse.data.remote.dto

import com.example.paypulse.data.remote.serialization.BigDecimalSerializer
import kotlinx.serialization.Serializable
import java.math.BigDecimal

@Serializable
data class ReportTotalsDto(
    val transactionCount: Long,
    val refundCount: Long,
    @Serializable(with = BigDecimalSerializer::class) val gross: BigDecimal,
    @Serializable(with = BigDecimalSerializer::class) val refunds: BigDecimal,
    val currency: String
)
