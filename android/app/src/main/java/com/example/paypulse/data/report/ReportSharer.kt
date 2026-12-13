package com.example.paypulse.data.report

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.paypulse.R
import com.example.paypulse.domain.report.StoredReport

class ReportSharer(
    private val context: Context,
    private val store: GeneratedReportStore
) {
    private val authority = "${context.packageName}.reports"

    fun shareIntent(report: StoredReport): Intent? {
        val file = store.file(report)
        if (!file.isFile) return null
        val uri = FileProvider.getUriForFile(context, authority, file, report.details.fileName)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = report.details.mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, report.details.fileName)
            clipData = ClipData.newRawUri(report.details.fileName, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(send, context.getString(R.string.report_share_title))
    }
}
