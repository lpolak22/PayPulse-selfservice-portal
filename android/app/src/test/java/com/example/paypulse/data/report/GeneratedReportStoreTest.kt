package com.example.paypulse.data.report

import com.example.paypulse.core.report.ReportPeriod
import com.example.paypulse.core.report.ReportType
import com.example.paypulse.domain.report.ReportFileDetails
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class GeneratedReportStoreTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val now = Instant.parse("2026-12-08T15:00:00Z")
    private val bytes = "Datum i vrijeme;Iznos\r\n".toByteArray()

    private fun store(directory: File = folder.root) =
        GeneratedReportStore(directory, Clock.fixed(now, ZoneOffset.UTC), UnconfinedTestDispatcher())

    private fun details(fileName: String = "report_weekly_2026-11-23_2026-11-29.csv", outletName: String? = null) =
        ReportFileDetails(
            fileName = fileName,
            mimeType = "text/csv",
            formatLabel = "CSV",
            type = ReportType.WEEKLY,
            period = ReportPeriod(LocalDate.of(2026, 11, 23), LocalDate.of(2026, 11, 29)),
            merchantName = "Konzum d.d.",
            outletName = outletName
        )

    @Test
    fun save_writesTheBytesUnderTheReportFileName() = runTest {
        val store = store()

        val saved = store.save(details(), bytes)

        val file = store.file(saved)
        assertEquals("report_weekly_2026-11-23_2026-11-29.csv", file.name)
        assertArrayEquals(bytes, file.readBytes())
    }

    @Test
    fun save_recordsTheSizeAndTheTime() = runTest {
        val saved = store().save(details(), bytes)

        assertEquals(bytes.size.toLong(), saved.sizeBytes)
        assertEquals(now, saved.createdAt)
    }

    @Test
    fun find_returnsTheSavedReportWithAllDetails() = runTest {
        val store = store()
        val saved = store.save(details(outletName = "Konzum Ilica"), bytes)

        assertEquals(saved, store.find(saved.id))
    }

    @Test
    fun allOutlets_isStoredAsNoOutletName() = runTest {
        val store = store()
        val saved = store.save(details(outletName = null), bytes)

        assertNull(store.find(saved.id)?.details?.outletName)
    }

    @Test
    fun reportsWithTheSameFileName_areKeptApart() = runTest {
        val store = store()

        val first = store.save(details(), "first".toByteArray())
        val second = store.save(details(), "second".toByteArray())

        assertNotEquals(store.file(first), store.file(second))
        assertEquals("first", store.file(first).readText())
        assertEquals("second", store.file(second).readText())
    }

    @Test
    fun find_returnsNothingWhenTheFileIsMissing() = runTest {
        val store = store()
        val saved = store.save(details(), bytes)

        store.file(saved).delete()

        assertNull(store.find(saved.id))
    }

    @Test(expected = IllegalArgumentException::class)
    fun fileNameWithAPath_isRejected() = runTest {
        store().save(details(fileName = "../report.csv"), bytes)
    }
}
