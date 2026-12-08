package com.example.paypulse.report.pdf

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.example.paypulse.core.report.Report
import java.io.File

internal object PdfFirstPage {

    fun render(report: Report, widthPx: Int, cacheDir: File): Bitmap {
        val statement = PdfStatement(report)
        val file = File.createTempFile("report-preview", ".pdf", cacheDir)
        try {
            file.outputStream().use { PdfStatementWriter().write(statement, it, statement.pages.take(1)) }
            return renderFirstPage(file, widthPx)
        } finally {
            file.delete()
        }
    }

    private fun renderFirstPage(file: File, widthPx: Int): Bitmap =
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
            PdfRenderer(descriptor).use { renderer ->
                renderer.openPage(0).use { page ->
                    val heightPx = widthPx * page.height / page.width
                    Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888).also { bitmap ->
                        bitmap.eraseColor(Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    }
                }
            }
        }
}
