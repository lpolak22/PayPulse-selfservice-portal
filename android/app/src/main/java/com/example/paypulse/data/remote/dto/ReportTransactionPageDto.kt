package com.example.paypulse.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ReportTransactionPageDto(
    val items: List<TransactionDto> = emptyList(),
    val nextAfterId: Long? = null
)
