package com.example.paypulse.report.pdf

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.paypulse.core.report.Report
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private const val A4_ASPECT_RATIO = PdfLayout.PAGE_WIDTH.toFloat() / PdfLayout.PAGE_HEIGHT
private const val MIN_PREVIEW_WIDTH_PX = 600
private const val MAX_PREVIEW_WIDTH_PX = 1600
private const val UNBOUNDED_PREVIEW_WIDTH_PX = 1080
private val PAPER_EDGE = Color(0xFFC9D0D9)
private val PAPER_LOADING = Color(0xFFF2F4F7)

internal sealed interface PdfPreviewState {
    data object Loading : PdfPreviewState
    data class Ready(val page: Bitmap) : PdfPreviewState
    data object Failed : PdfPreviewState
}

@Composable
internal fun PdfPagePreview(report: Report, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier) {
        val widthPx = if (constraints.hasBoundedWidth) {
            constraints.maxWidth.coerceIn(MIN_PREVIEW_WIDTH_PX, MAX_PREVIEW_WIDTH_PX)
        } else {
            UNBOUNDED_PREVIEW_WIDTH_PX
        }
        val state by rememberFirstPage(report, widthPx)
        PdfPreviewContent(state)
    }
}

@Composable
private fun rememberFirstPage(report: Report, widthPx: Int) = LocalContext.current.cacheDir.let { cacheDir ->
    produceState<PdfPreviewState>(PdfPreviewState.Loading, report, widthPx) {
        value = withContext(Dispatchers.IO) { renderState(report, widthPx, cacheDir) }
    }
}

private fun renderState(report: Report, widthPx: Int, cacheDir: File): PdfPreviewState =
    runCatching { PdfFirstPage.render(report, widthPx, cacheDir) }
        .fold(onSuccess = { PdfPreviewState.Ready(it) }, onFailure = { PdfPreviewState.Failed })

@Composable
private fun PdfPreviewContent(state: PdfPreviewState) {
    val paper = Modifier
        .fillMaxWidth()
        .aspectRatio(A4_ASPECT_RATIO)
        .border(1.dp, PAPER_EDGE)
    when (state) {
        is PdfPreviewState.Ready -> Image(
            bitmap = state.page.asImageBitmap(),
            contentDescription = "Prva stranica PDF izvještaja",
            modifier = paper
        )
        PdfPreviewState.Loading -> Box(paper.background(PAPER_LOADING))
        PdfPreviewState.Failed -> Box(paper.padding(16.dp), contentAlignment = Alignment.Center) {
            BasicText("Pregled PDF izvještaja nije dostupan.")
        }
    }
}
