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
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class GeneratedReportStoreTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val now = Instant.parse("2026-12-08T15:00:00Z")
    private val bytes = "Datum i vrijeme;Iznos\r\n".toByteArray()

    private fun store(directory: File = folder.root, clock: Clock = Clock.fixed(now, ZoneOffset.UTC)) =
        GeneratedReportStore(directory, clock, UnconfinedTestDispatcher())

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
    fun filterDetails_areKeptAfterTheAppIsRestarted() = runTest {
        val details = details().copy(formatId = "csv", merchantId = 7, outletIds = setOf(11, 12))
        val saved = store().save(details, bytes)

        assertEquals(details, store().find(saved.id)?.details)
    }

    @Test
    fun olderReportWithoutFilterDetails_isStillListed() = runTest {
        File(folder.root, "older").apply { mkdirs() }.let {
            it.resolve("report.csv").writeBytes(bytes)
            it.resolve("report.json").writeText(OLDER_REPORT_JSON)
        }

        val listed = store().list().single()

        assertEquals("older", listed.id)
        assertNull(listed.details.formatId)
        assertNull(listed.details.toFilter())
        assertEquals(emptySet<Long>(), listed.details.outletIds)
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

    @Test
    fun list_isEmptyBeforeAnythingIsSaved() = runTest {
        assertEquals(emptyList<Any>(), store(File(folder.root, "reports")).list())
    }

    @Test
    fun list_returnsTheNewestReportFirst() = runTest {
        val store = store(clock = MinuteClock(now))
        val oldest = store.save(details(fileName = "report_daily_2026-12-01_2026-12-01.csv"), bytes)
        val middle = store.save(details(fileName = "report_weekly_2026-11-23_2026-11-29.pdf"), bytes)
        val newest = store.save(details(fileName = "report_monthly_2026-11-01_2026-11-30.csv"), bytes)

        assertEquals(listOf(newest, middle, oldest), store.list())
    }

    @Test
    fun list_isKeptAfterTheAppIsRestarted() = runTest {
        val saved = store().save(details(outletName = "Konzum Ilica"), bytes)

        val afterRestart = store().list()

        assertEquals(listOf(saved), afterRestart)
    }

    @Test
    fun list_hasEverythingTheGeneratedReportsListShows() = runTest {
        store().save(details(outletName = "Konzum Ilica"), bytes)

        val listed = store().list().single()

        assertEquals("CSV", listed.details.formatLabel)
        assertEquals(ReportType.WEEKLY, listed.details.type)
        assertEquals(LocalDate.of(2026, 11, 23), listed.details.period.from)
        assertEquals("Konzum d.d.", listed.details.merchantName)
        assertEquals("Konzum Ilica", listed.details.outletName)
        assertEquals(bytes.size.toLong(), listed.sizeBytes)
    }

    @Test
    fun list_skipsAReportWithoutItsFile() = runTest {
        val store = store()
        val kept = store.save(details(), bytes)
        val lost = store.save(details(), bytes)

        store.file(lost).delete()

        assertEquals(listOf(kept), store.list())
    }

    @Test
    fun list_skipsAReportWithBrokenDetails() = runTest {
        val store = store()
        val kept = store.save(details(), bytes)
        File(folder.root, "broken").apply { mkdirs() }.resolve("report.json").writeText("{not json")

        assertEquals(listOf(kept), store.list())
    }

    @Test(expected = IllegalArgumentException::class)
    fun fileNameWithAPath_isRejected() = runTest {
        store().save(details(fileName = "../report.csv"), bytes)
    }
}

private const val OLDER_REPORT_JSON = """{
    "id": "older",
    "fileName": "report.csv",
    "mimeType": "text/csv",
    "formatLabel": "CSV",
    "type": "WEEKLY",
    "from": "2026-11-23",
    "to": "2026-11-29",
    "merchantName": "Konzum d.d.",
    "sizeBytes": 23,
    "createdAt": "2026-12-08T15:00:00Z"
}"""

private class MinuteClock(private var next: Instant) : Clock() {
    override fun instant(): Instant = next.also { next = next.plusSeconds(60) }
    override fun getZone(): ZoneId = ZoneOffset.UTC
    override fun withZone(zone: ZoneId): Clock = this
}
