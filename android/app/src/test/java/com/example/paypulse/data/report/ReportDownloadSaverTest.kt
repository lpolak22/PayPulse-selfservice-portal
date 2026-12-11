package com.example.paypulse.data.report

import com.example.paypulse.core.report.ReportPeriod
import com.example.paypulse.core.report.ReportType
import com.example.paypulse.domain.report.ReportFileDetails
import com.example.paypulse.domain.report.ReportSaveResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class ReportDownloadSaverTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val bytes = "Datum i vrijeme;Iznos\r\n".toByteArray()
    private val writer = FakeDownloadsWriter()
    private val store by lazy { GeneratedReportStore(folder.root, ioDispatcher = UnconfinedTestDispatcher()) }
    private val saver by lazy { ReportDownloadSaver(store, writer, UnconfinedTestDispatcher()) }

    private val details = ReportFileDetails(
        fileName = "report_weekly_2026-11-23_2026-11-29.csv",
        mimeType = "text/csv",
        formatLabel = "CSV",
        type = ReportType.WEEKLY,
        period = ReportPeriod(LocalDate.of(2026, 11, 23), LocalDate.of(2026, 11, 29)),
        merchantName = "Konzum d.d.",
        outletName = null
    )

    @Test
    fun save_copiesTheFileToDownloadsWithItsNameAndType() = runTest {
        val report = store.save(details, bytes)

        val result = saver.save(report)

        assertEquals(ReportSaveResult.Saved("report_weekly_2026-11-23_2026-11-29.csv"), result)
        assertEquals("text/csv", writer.mimeType)
        assertArrayEquals(bytes, writer.bytes)
    }

    @Test
    fun save_returnsTheNameThatDownloadsGaveTheFile() = runTest {
        writer.savedName = "report_weekly_2026-11-23_2026-11-29 (1).csv"
        val report = store.save(details, bytes)

        assertEquals(ReportSaveResult.Saved("report_weekly_2026-11-23_2026-11-29 (1).csv"), saver.save(report))
    }

    @Test
    fun writerError_isReportedAsFailed() = runTest {
        writer.failure = IOException("disk full")
        val report = store.save(details, bytes)

        assertEquals(ReportSaveResult.Failed, saver.save(report))
    }

    @Test
    fun missingFile_isReportedAsFailedWithoutWriting() = runTest {
        val report = store.save(details, bytes)
        store.file(report).delete()

        assertEquals(ReportSaveResult.Failed, saver.save(report))
        assertEquals(null, writer.bytes)
    }

    @Test
    fun downloadsNotAvailable_isReportedAsFailed() = runTest {
        writer.available = false
        val report = store.save(details, bytes)

        assertFalse(saver.isAvailable)
        assertEquals(ReportSaveResult.Failed, saver.save(report))
    }
}

private class FakeDownloadsWriter : DownloadsWriter {
    var available = true
    var savedName: String? = null
    var failure: Exception? = null
    var mimeType: String? = null
    var bytes: ByteArray? = null

    override val isAvailable: Boolean
        get() = available

    override fun write(fileName: String, mimeType: String, source: File): String {
        failure?.let { throw it }
        this.mimeType = mimeType
        bytes = source.readBytes()
        return savedName ?: fileName
    }
}
