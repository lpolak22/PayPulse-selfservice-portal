package com.example.paypulse.report.pdf

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class PdfStatementWriterTest {

    @Test
    fun manyTransactions_giveSeveralA4Pages() {
        val statement = PdfStatement(TestReports.monthly(transactionCount = 250))
        val file = write(statement)

        assertTrue(file.readBytes().decodeToString(endIndex = 5) == "%PDF-")
        open(file) { renderer ->
            assertEquals(statement.pages.size, renderer.pageCount)
            renderer.openPage(renderer.pageCount - 1).use { page ->
                assertEquals(PdfLayout.PAGE_WIDTH, page.width)
                assertEquals(PdfLayout.PAGE_HEIGHT, page.height)
            }
        }
    }

    @Test
    fun reportWithoutTransactions_isOneDrawnPage() {
        val file = write(PdfStatement(TestReports.monthly(transactionCount = 0)))

        open(file) { renderer ->
            assertEquals(1, renderer.pageCount)
            assertTrue(hasInk(renderer))
        }
    }

    private fun write(statement: PdfStatement): File {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File.createTempFile("statement", ".pdf", context.cacheDir)
        file.outputStream().use { PdfStatementWriter().write(statement, it) }
        return file
    }

    private fun open(file: File, check: (PdfRenderer) -> Unit) {
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
            PdfRenderer(descriptor).use(check)
        }
        file.delete()
    }

    private fun hasInk(renderer: PdfRenderer): Boolean = renderer.openPage(0).use { page ->
        val bitmap = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.WHITE)
        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        val pixels = IntArray(bitmap.width * bitmap.height).also { bitmap.getPixels(it, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height) }
        pixels.any { it != Color.WHITE }
    }
}
