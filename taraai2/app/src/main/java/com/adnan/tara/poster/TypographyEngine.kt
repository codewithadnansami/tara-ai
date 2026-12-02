package com.adnan.tara.poster

import android.graphics.*
import com.adnan.tara.domain.models.DesignStyle

object TypographyEngine {

    fun drawTextInBounds(
        canvas: Canvas,
        text: String,
        bounds: RectF,
        maxFontSize: Float,
        textColor: Int,
        isBold: Boolean = true,
        alignment: Paint.Align = Paint.Align.CENTER,
        hasShadow: Boolean = false,
        maxLines: Int = 3
    ): Float {
        if (text.isBlank()) return bounds.top

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textAlign = alignment
            typeface = if (isBold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.DEFAULT
            if (hasShadow) {
                setShadowLayer(8f, 2f, 4f, Color.parseColor("#80000000"))
            }
        }

        var fontSize = maxFontSize
        var lines: List<String>

        do {
            paint.textSize = fontSize
            lines = breakTextIntoLines(text, paint, bounds.width())
            if (lines.size <= maxLines || fontSize <= 18f) break
            fontSize -= 2f
        } while (fontSize > 18f)

        val fm = paint.fontMetrics
        val lineHeight = fm.descent - fm.ascent + 8f
        val totalHeight = lines.size * lineHeight

        val startY = when {
            alignment == Paint.Align.CENTER -> bounds.centerY() - (totalHeight / 2f) - fm.ascent
            else -> bounds.top - fm.ascent
        }

        for (i in lines.indices) {
            val line = lines[i]
            val x = when (alignment) {
                Paint.Align.CENTER -> bounds.centerX()
                Paint.Align.RIGHT -> bounds.right
                else -> bounds.left
            }
            val y = startY + (i * lineHeight)
            if (y <= bounds.bottom + lineHeight) {
                canvas.drawText(line, x, y, paint)
            }
        }

        return startY + (lines.size * lineHeight)
    }

    fun drawBadge(
        canvas: Canvas,
        text: String,
        centerX: Float,
        centerY: Float,
        bgColor: Int,
        textColor: Int,
        fontSize: Float = 24f
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = fontSize
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val textWidth = paint.measureText(text)
        val paddingX = 28f
        val paddingY = 14f

        val badgeRect = RectF(
            centerX - (textWidth / 2f) - paddingX,
            centerY - (fontSize / 2f) - paddingY,
            centerX + (textWidth / 2f) + paddingX,
            centerY + (fontSize / 2f) + paddingY
        )

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bgColor
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(badgeRect, 24f, 24f, bgPaint)

        paint.color = textColor
        paint.textAlign = Paint.Align.CENTER
        val fm = paint.fontMetrics
        val baseline = centerY - (fm.ascent + fm.descent) / 2f
        canvas.drawText(text, centerX, baseline, paint)
    }

    fun drawCTAButton(
        canvas: Canvas,
        text: String,
        rect: RectF,
        designStyle: DesignStyle
    ) {
        val (btnColor1, btnColor2, textColor) = when (designStyle) {
            DesignStyle.PREMIUM_TECHNOLOGY -> Triple("#3B82F6", "#2563EB", Color.WHITE)
            DesignStyle.MODERN_GRADIENT -> Triple("#EC4899", "#8B5CF6", Color.WHITE)
            DesignStyle.PROFESSIONAL_CORPORATE -> Triple("#2563EB", "#1D4ED8", Color.WHITE)
            DesignStyle.CREATIVE_3D -> Triple("#06B6D4", "#3B82F6", Color.WHITE)
        }

        val btnPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                Color.parseColor(btnColor1), Color.parseColor(btnColor2),
                Shader.TileMode.CLAMP
            )
            style = Paint.Style.FILL
        }

        // Draw shadow under CTA button
        val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#40000000")
        }
        val shadowRect = RectF(rect.left, rect.top + 6f, rect.right, rect.bottom + 6f)
        canvas.drawRoundRect(shadowRect, 28f, 28f, shadowPaint)

        canvas.drawRoundRect(rect, 28f, 28f, btnPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = rect.height() * 0.42f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val fm = textPaint.fontMetrics
        val baseline = rect.centerY() - (fm.ascent + fm.descent) / 2f
        canvas.drawText(text, rect.centerX(), baseline, textPaint)
    }

    private fun breakTextIntoLines(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = ""

        for (word in words) {
            val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(candidate) <= maxWidth) {
                currentLine = candidate
            } else {
                if (currentLine.isNotEmpty()) lines.add(currentLine)
                currentLine = word
            }
        }
        if (currentLine.isNotEmpty()) lines.add(currentLine)

        return lines
    }
}
