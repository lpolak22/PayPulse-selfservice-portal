package com.example.paypulse.domain.outlet

import com.example.paypulse.domain.terminal.Terminal

data class OutletDetails(
    val id: Long,
    val outletId: String?,
    val name: String,
    val address: String?,
    val city: String?,
    val postalCode: String?,
    val country: String?,
    val phone: String?,
    val email: String?,
    val status: OutletStatus?,
    val merchant: OutletMerchant,
    val terminals: List<Terminal>
)

data class OutletMerchant(
    val id: Long,
    val name: String
)
