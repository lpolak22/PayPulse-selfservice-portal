package com.example.paypulse.domain.report

import com.example.paypulse.core.report.Report
import com.example.paypulse.core.report.ReportFilter
import com.example.paypulse.core.report.ReportFormat
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.UUID

class ReportGenerator(
    private val repository: ReportRepository,
    private val exportDispatcher: CoroutineDispatcher = Dispatchers.Default
) {
    suspend fun generate(filter: ReportFilter, format: ReportFormat): GenerationResult =
        when (val result = repository.load(filter)) {
            is ReportResult.Success -> export(result.report, format)
            ReportResult.NoData -> GenerationResult.NoData
            ReportResult.Failed -> GenerationResult.Failed
        }

    private suspend fun export(report: Report, format: ReportFormat): GenerationResult =
        withContext(exportDispatcher) {
            try {
                val bytes = format.exportToBytes(report)
                GenerationResult.Generated(GeneratedReport(UUID.randomUUID().toString(), report, format.id, bytes))
            } catch (error: Exception) {
                GenerationResult.Failed
            }
        }
}

private fun ReportFormat.exportToBytes(report: Report): ByteArray =
    ByteArrayOutputStream().use { output ->
        export(report, output)
        output.toByteArray()
    }
