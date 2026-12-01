package com.example.paypulse.core.report

import java.util.ServiceLoader

object ReportFormats {

    fun available(classLoader: ClassLoader = ReportFormat::class.java.classLoader!!): List<ReportFormat> =
        ServiceLoader.load(ReportFormat::class.java, classLoader)
            .sortedBy { it.id }
}
