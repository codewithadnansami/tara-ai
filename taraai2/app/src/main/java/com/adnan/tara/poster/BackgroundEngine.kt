package com.adnan.tara.poster

import android.graphics.*
import com.adnan.tara.domain.models.CourseCategory
import com.adnan.tara.domain.models.DesignStyle

object BackgroundEngine {

    fun renderBackground(
        canvas: Canvas,
        width: Int,
        height: Int,
        style: DesignStyle,
        category: CourseCategory
    ) {
        when (style) {
            DesignStyle.PREMIUM_TECHNOLOGY -> renderTechBackground(canvas, width, height, category)
            DesignStyle.MODERN_GRADIENT -> renderGradientBackground(canvas, width, height, category)
            DesignStyle.PROFESSIONAL_CORPORATE -> renderCorporateBackground(canvas, width, height, category)
            DesignStyle.CREATIVE_3D -> renderCreative3DBackground(canvas, width, height, category)
        }
    }

    private fun renderTechBackground(canvas: Canvas, w: Int, h: Int, cat: CourseCategory) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Base dark navy
        paint.color = Color.parseColor("#0A0E1A")
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)

        // Electric blue radial glow top right
        val glowShader1 = RadialGradient(
            w * 0.85f, h * 0.15f, w * 0.6f,
            intHighAlphaColor("#3B82F6", 120),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        paint.shader = glowShader1
        canvas.drawCircle(w * 0.85f, h * 0.15f, w * 0.6f, paint)

        // Violet radial glow bottom left
        val glowShader2 = RadialGradient(
            w * 0.15f, h * 0.85f, w * 0.7f,
            intHighAlphaColor("#8B5CF6", 100),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        paint.shader = glowShader2
        canvas.drawCircle(w * 0.15f, h * 0.85f, w * 0.7f, paint)
        paint.shader = null

        // Grid lines / Circuit lines
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E3A8A")
            strokeWidth = 2f
            style = Paint.Style.STROKE
            alpha = 60
        }

        val step = (w / 12).toFloat()
        for (i in 0..12) {
            val x = i * step
            canvas.drawLine(x, 0f, x, h.toFloat(), linePaint)
        }
        val vStep = (h / 16).toFloat()
        for (j in 0..16) {
            val y = j * vStep
            canvas.drawLine(0f, y, w.toFloat(), y, linePaint)
        }

        // Scientific / Tech Nodes
        val nodePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#60A5FA")
            style = Paint.Style.FILL
            alpha = 180
        }
        val nodePoints = listOf(
            PointF(w * 0.2f, h * 0.25f),
            PointF(w * 0.35f, h * 0.22f),
            PointF(w * 0.8f, h * 0.35f),
            PointF(w * 0.75f, h * 0.65f),
            PointF(w * 0.25f, h * 0.75f)
        )

        for (p in nodePoints) {
            canvas.drawCircle(p.x, p.y, 6f, nodePaint)
        }

        val nodeLinkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#3B82F6")
            strokeWidth = 1.5f
            style = Paint.Style.STROKE
            pathEffect = DashPathEffect(floatArrayOf(10f, 10f), 0f)
            alpha = 120
        }
        canvas.drawLine(nodePoints[0].x, nodePoints[0].y, nodePoints[1].x, nodePoints[1].y, nodeLinkPaint)
        canvas.drawLine(nodePoints[2].x, nodePoints[2].y, nodePoints[3].x, nodePoints[3].y, nodeLinkPaint)

        // Accent top glowing bar
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, w.toFloat(), 0f, Color.parseColor("#3B82F6"), Color.parseColor("#8B5CF6"), Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w.toFloat(), 12f, barPaint)
    }

    private fun renderGradientBackground(canvas: Canvas, w: Int, h: Int, cat: CourseCategory) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Vibrant linear gradient background
        val (startCol, endCol) = when (cat) {
            CourseCategory.SCIENCE -> "#1E1B4B" to "#4C1D95"
            CourseCategory.PROGRAMMING -> "#064E3B" to "#0284C7"
            CourseCategory.BUSINESS -> "#312E81" to "#831843"
            else -> "#4C1D95" to "#BE185D"
        }

        val bgShader = LinearGradient(
            0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(Color.parseColor(startCol), Color.parseColor(endCol)),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
        paint.shader = bgShader
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null

        // Diagonal translucent stripe accent
        val stripePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            alpha = 15
            style = Paint.Style.FILL
        }

        val stripePath = Path().apply {
            moveTo(w * 0.3f, 0f)
            lineTo(w * 0.7f, 0f)
            lineTo(w * 0.2f, h.toFloat())
            lineTo(-w * 0.2f, h.toFloat())
            close()
        }
        canvas.drawPath(stripePath, stripePaint)

        // Soft floating circles
        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            alpha = 10
        }
        canvas.drawCircle(w * 0.9f, h * 0.8f, w * 0.35f, circlePaint)
        canvas.drawCircle(w * 0.1f, h * 0.3f, w * 0.25f, circlePaint)
    }

    private fun renderCorporateBackground(canvas: Canvas, w: Int, h: Int, cat: CourseCategory) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Clean light slate background
        paint.color = Color.parseColor("#F8FAFC")
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)

        // Dark corporate header block
        paint.color = Color.parseColor("#1E293B")
        canvas.drawRect(0f, 0f, w.toFloat(), h * 0.22f, paint)

        // Accent divider line
        paint.color = Color.parseColor("#2563EB")
        canvas.drawRect(0f, h * 0.22f, w.toFloat(), h * 0.22f + 8f, paint)

        // Double border frame inside body
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 3f
            style = Paint.Style.STROKE
        }
        val margin = w * 0.04f
        canvas.drawRect(margin, h * 0.25f, w - margin, h - margin, framePaint)

        // Subtle side accent pillar
        val pillarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#3B82F6")
            style = Paint.Style.FILL
        }
        canvas.drawRect(margin, h * 0.25f, margin + 12f, h - margin, pillarPaint)
    }

    private fun renderCreative3DBackground(canvas: Canvas, w: Int, h: Int, cat: CourseCategory) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Deep 3D space background
        paint.color = Color.parseColor("#0F172A")
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)

        // 3D Sphere 1 (Top Left)
        draw3DSphere(canvas, w * 0.2f, h * 0.18f, w * 0.18f, "#06B6D4", "#3B82F6")

        // 3D Sphere 2 (Bottom Right)
        draw3DSphere(canvas, w * 0.82f, h * 0.78f, w * 0.22f, "#8B5CF6", "#EC4899")

        // Glassmorphism Card Container in center
        val glassPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            alpha = 180
            style = Paint.Style.FILL
        }
        val glassBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            strokeWidth = 3f
            style = Paint.Style.STROKE
            alpha = 140
        }

        val cardRect = RectF(w * 0.05f, h * 0.24f, w * 0.95f, h * 0.82f)
        canvas.drawRoundRect(cardRect, 32f, 32f, glassPaint)
        canvas.drawRoundRect(cardRect, 32f, 32f, glassBorder)

        // Floating 3D Cube accent top right
        val cubePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#38BDF8")
            alpha = 120
            style = Paint.Style.FILL
        }
        canvas.save()
        canvas.translate(w * 0.85f, h * 0.22f)
        canvas.rotate(25f)
        canvas.drawRect(-30f, -30f, 30f, 30f, cubePaint)
        canvas.restore()
    }

    private fun draw3DSphere(canvas: Canvas, cx: Float, cy: Float, radius: Float, color1: String, color2: String) {
        val spherePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val shader = RadialGradient(
            cx - radius * 0.3f, cy - radius * 0.3f, radius * 1.3f,
            intArrayOf(Color.WHITE, Color.parseColor(color1), Color.parseColor(color2)),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        spherePaint.shader = shader
        canvas.drawCircle(cx, cy, radius, spherePaint)
    }

    private fun intHighAlphaColor(hex: String, alpha: Int): Int {
        val c = Color.parseColor(hex)
        return Color.argb(alpha, Color.red(c), Color.green(c), Color.blue(c))
    }
}
