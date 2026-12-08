package com.example.paypulse.report.pdf

import android.graphics.Canvas
import android.graphics.Paint

private const val ELLIPSIS = "…"

internal fun Canvas.drawTextInBox(
    text: String,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    paint: Paint,
    alignRight: Boolean = false
) {
    val fitted = fitText(text, width, paint)
    val x = if (alignRight) left + width - paint.measureText(fitted) else left
    val baseline = top + height / 2 - (paint.ascent() + paint.descent()) / 2
    drawText(fitted, x, baseline, paint)
}

internal fun fitText(text: String, width: Float, paint: Paint): String {
    if (paint.measureText(text) <= width) return text
    val room = (width - paint.measureText(ELLIPSIS)).coerceAtLeast(0f)
    val visible = paint.breakText(text, true, room, null)
    return text.take(visible).trimEnd() + ELLIPSIS
}
