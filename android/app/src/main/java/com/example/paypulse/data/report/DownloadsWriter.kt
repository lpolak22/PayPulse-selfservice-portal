package com.example.paypulse.data.report

import java.io.File

interface DownloadsWriter {
    val isAvailable: Boolean

    fun write(fileName: String, mimeType: String, source: File): String
}
