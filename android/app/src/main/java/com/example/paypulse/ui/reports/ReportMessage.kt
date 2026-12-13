package com.example.paypulse.ui.reports

sealed interface ReportMessage {
    data class Saved(val fileName: String) : ReportMessage
    data object SaveFailed : ReportMessage
    data object ShareFailed : ReportMessage
}
