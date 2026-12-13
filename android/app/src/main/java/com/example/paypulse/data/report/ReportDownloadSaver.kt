package com.example.paypulse.data.report

import com.example.paypulse.domain.report.ReportDownloads
import com.example.paypulse.domain.report.ReportSaveResult
import com.example.paypulse.domain.report.StoredReport
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

class ReportDownloadSaver(
    private val store: GeneratedReportStore,
    private val writer: DownloadsWriter,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ReportDownloads {
    override val isAvailable: Boolean
        get() = writer.isAvailable

    override suspend fun save(report: StoredReport): ReportSaveResult = withContext(ioDispatcher) {
        val file = store.file(report)
        if (!writer.isAvailable || !file.isFile) return@withContext ReportSaveResult.Failed
        try {
            ReportSaveResult.Saved(writer.write(report.details.fileName, report.details.mimeType, file))
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            ReportSaveResult.Failed
        }
    }
}
