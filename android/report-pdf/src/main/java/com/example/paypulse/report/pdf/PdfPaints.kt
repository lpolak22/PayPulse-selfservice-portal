package com.example.paypulse.report.pdf

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface

internal class PdfPaints {
    val title = textPaint(16f, bold = true, color = INK)
    val sectionTitle = textPaint(10f, bold = true, color = INK)
    val label = textPaint(9f, bold = true, color = MUTED)
    val value = textPaint(9f, bold = false, color = INK)
    val tableHeader = textPaint(8f, bold = true, color = Color.WHITE)
    val cell = textPaint(8f, bold = false, color = INK)
    val footer = textPaint(8f, bold = false, color = MUTED)
    val headerFill = fillPaint(HEADER_FILL)
    val stripeFill = fillPaint(STRIPE_FILL)
    val rule = fillPaint(RULE).apply { strokeWidth = 0.5f }

    private fun textPaint(size: Float, bold: Boolean, color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size
        typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        this.color = color
    }

    private fun fillPaint(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        this.color = color
    }

    private companion object {
        const val INK = 0xFF1B1F24.toInt()
        const val MUTED = 0xFF5F6B7A.toInt()
        const val HEADER_FILL = 0xFF1F3A5F.toInt()
        const val STRIPE_FILL = 0xFFF2F4F7.toInt()
        const val RULE = 0xFFC9D0D9.toInt()
    }
}
