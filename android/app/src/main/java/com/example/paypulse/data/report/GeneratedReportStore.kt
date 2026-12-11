package com.example.paypulse.data.report

import com.example.paypulse.domain.report.GeneratedReportRepository
import com.example.paypulse.domain.report.ReportFileDetails
import com.example.paypulse.domain.report.StoredReport
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.time.Clock
import java.util.UUID

class GeneratedReportStore(
    private val directory: File,
    private val clock: Clock = Clock.systemUTC(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val newId: () -> String = { UUID.randomUUID().toString() }
) : GeneratedReportRepository {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun save(details: ReportFileDetails, bytes: ByteArray): StoredReport = withContext(ioDispatcher) {
        require(isPlainFileName(details.fileName)) { "Report file name must not contain a path: ${details.fileName}" }
        val report = StoredReport(newId(), details, bytes.size.toLong(), clock.instant())
        val reportDirectory = reportDirectory(report.id).apply { mkdirs() }
        File(reportDirectory, details.fileName).writeBytes(bytes)
        writeMetadata(reportDirectory, report)
        report
    }

    override suspend fun find(id: String): StoredReport? = withContext(ioDispatcher) {
        readMetadata(reportDirectory(id))
    }

    override suspend fun list(): List<StoredReport> = withContext(ioDispatcher) {
        directory.listFiles().orEmpty()
            .filter { it.isDirectory }
            .mapNotNull(::readMetadata)
            .sortedByDescending { it.createdAt }
    }

    fun file(report: StoredReport): File = File(reportDirectory(report.id), report.details.fileName)

    private fun writeMetadata(reportDirectory: File, report: StoredReport) {
        val temporary = File(reportDirectory, METADATA_FILE + TEMPORARY_SUFFIX)
        temporary.writeText(json.encodeToString(StoredReportJson.serializer(), StoredReportJson.from(report)))
        temporary.renameTo(File(reportDirectory, METADATA_FILE))
    }

    private fun readMetadata(reportDirectory: File): StoredReport? {
        val metadata = File(reportDirectory, METADATA_FILE)
        if (!metadata.isFile) return null
        val report = runCatching { json.decodeFromString(StoredReportJson.serializer(), metadata.readText()) }
            .getOrNull()
            ?.toStoredReport()
        return report?.takeIf { file(it).isFile }
    }

    private fun reportDirectory(id: String): File = File(directory, id)

    private fun isPlainFileName(fileName: String): Boolean =
        fileName.isNotBlank() && fileName.none { it == '/' || it == '\\' } && fileName != "." && fileName != ".."

    private companion object {
        const val METADATA_FILE = "report.json"
        const val TEMPORARY_SUFFIX = ".tmp"
    }
}
