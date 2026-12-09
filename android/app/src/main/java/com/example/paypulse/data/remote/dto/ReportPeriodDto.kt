package com.example.paypulse.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ReportPeriodDto(
    val from: String,
    val to: String
)
