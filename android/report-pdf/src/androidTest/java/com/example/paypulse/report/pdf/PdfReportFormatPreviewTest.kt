package com.example.paypulse.report.pdf

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream

@RunWith(AndroidJUnit4::class)
class PdfReportFormatPreviewTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun preview_showsTheFirstPage() {
        val report = TestReports.monthly(transactionCount = 250)
        compose.setContent { PdfReportFormat().Preview(report, Modifier) }

        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodes(hasContentDescription(PAGE_DESCRIPTION)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithContentDescription(PAGE_DESCRIPTION).assertIsDisplayed()
    }

    @Test
    fun firstPage_isRenderedAtTheRequestedWidthInA4Proportions() {
        val cacheDir = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
        val page = PdfFirstPage.render(TestReports.monthly(transactionCount = 250), widthPx = 1000, cacheDir = cacheDir)

        assertEquals(1000, page.width)
        assertEquals(1000 * PdfLayout.PAGE_HEIGHT / PdfLayout.PAGE_WIDTH, page.height)
        assertTrue(cacheDir.listFiles().orEmpty().none { it.name.startsWith("report-preview") })
    }

    @Test
    fun export_writesAPdfFile() {
        val output = ByteArrayOutputStream()
        PdfReportFormat().export(TestReports.monthly(transactionCount = 3), output)

        assertEquals("%PDF-", output.toByteArray().decodeToString(endIndex = 5))
    }

    private companion object {
        const val PAGE_DESCRIPTION = "Prva stranica PDF izvještaja"
    }
}
