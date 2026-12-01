package com.example.paypulse.core.report

import java.util.ServiceConfigurationError
import java.util.ServiceLoader

private const val MAX_BROKEN_FORMATS = 10

object ReportFormats {

    fun available(classLoader: ClassLoader = ReportFormat::class.java.classLoader!!): List<ReportFormat> {
        val formats = loadEach(ServiceLoader.load(ReportFormat::class.java, classLoader).iterator())
        val duplicateIds = formats.groupBy { it.id }.filterValues { it.size > 1 }.keys
        check(duplicateIds.isEmpty()) { "Report format ids must be unique, found duplicates: $duplicateIds" }
        return formats.sortedBy { it.id }
    }

    private fun loadEach(providers: Iterator<ReportFormat>): List<ReportFormat> {
        val formats = mutableListOf<ReportFormat>()
        var brokenFormats = 0
        while (brokenFormats < MAX_BROKEN_FORMATS) {
            try {
                if (!providers.hasNext()) break
                formats += providers.next()
            } catch (error: ServiceConfigurationError) {
                brokenFormats++
            }
        }
        return formats
    }
}
