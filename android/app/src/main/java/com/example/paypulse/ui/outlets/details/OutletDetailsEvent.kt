package com.example.paypulse.ui.outlets.details

sealed interface OutletDetailsEvent {
    data object BackClicked : OutletDetailsEvent
    data object MerchantsClicked : OutletDetailsEvent
    data class MerchantClicked(val id: Long) : OutletDetailsEvent
    data class ContactClicked(val link: ContactLink) : OutletDetailsEvent
    data class TerminalClicked(val id: Long) : OutletDetailsEvent
    data object Retry : OutletDetailsEvent
}
