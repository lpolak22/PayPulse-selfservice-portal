package com.example.paypulse.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class OutletDetailsDto(
    val id: Long,
    val outletId: String? = null,
    val name: String,
    val address: String? = null,
    val city: String? = null,
    val postalCode: String? = null,
    val country: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val status: String? = null,
    val merchant: TerminalRefDto,
    val terminals: List<OutletTerminalDto> = emptyList()
)

@Serializable
data class OutletTerminalDto(
    val id: Long,
    val terminalId: String,
    val type: String,
    val status: String
)
