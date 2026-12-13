package com.example.paypulse.data.report

import android.content.Intent
import android.net.Uri
import androidx.core.content.IntentCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.paypulse.core.report.ReportPeriod
import com.example.paypulse.core.report.ReportType
import com.example.paypulse.domain.report.ReportFileDetails
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class ReportSharerTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val directory = File(context.filesDir, "reports/sharer-test")
    private val store = GeneratedReportStore(directory)
    private val sharer = ReportSharer(context, store)
    private val content = "Datum i vrijeme;Iznos\r\nčćšžđ;12,50\r\n"

    private val details = ReportFileDetails(
        fileName = "report_weekly_2026-11-23_2026-11-29.csv",
        mimeType = "text/csv",
        formatLabel = "CSV",
        type = ReportType.WEEKLY,
        period = ReportPeriod(LocalDate.of(2026, 11, 23), LocalDate.of(2026, 11, 29)),
        merchantName = "Konzum d.d.",
        outletName = null
    )

    @After
    fun deleteTestReports() {
        directory.deleteRecursively()
    }

    @Test
    fun shareIntent_sendsTheFileWithItsTypeAndName() {
        val report = runBlocking { store.save(details, content.toByteArray()) }

        val send = sendIntent(sharer.shareIntent(report))

        assertEquals(Intent.ACTION_SEND, send.action)
        assertEquals("text/csv", send.type)
        assertEquals("report_weekly_2026-11-23_2026-11-29.csv", send.getStringExtra(Intent.EXTRA_SUBJECT))
        assertTrue(send.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
    }

    @Test
    fun sharedUri_givesTheSameBytesAsTheStoredFile() {
        val report = runBlocking { store.save(details, content.toByteArray()) }

        val uri = sharedUri(sendIntent(sharer.shareIntent(report)))

        assertEquals("${context.packageName}.reports", uri.authority)
        val shared = context.contentResolver.openInputStream(uri)!!.use { it.readBytes().toString(Charsets.UTF_8) }
        assertEquals(content, shared)
    }

    @Test
    fun missingFile_cannotBeShared() {
        val report = runBlocking { store.save(details, content.toByteArray()) }
        store.file(report).delete()

        assertNull(sharer.shareIntent(report))
    }

    private fun sendIntent(chooser: Intent?): Intent {
        assertNotNull(chooser)
        assertEquals(Intent.ACTION_CHOOSER, chooser!!.action)
        return IntentCompat.getParcelableExtra(chooser, Intent.EXTRA_INTENT, Intent::class.java)!!
    }

    private fun sharedUri(send: Intent): Uri =
        IntentCompat.getParcelableExtra(send, Intent.EXTRA_STREAM, Uri::class.java)!!
}
