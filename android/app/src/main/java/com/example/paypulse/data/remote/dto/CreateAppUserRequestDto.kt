package com.example.paypulse.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateAppUserRequestDto(
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String? = null,
    val role: String
)
