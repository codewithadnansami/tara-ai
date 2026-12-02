package com.adnan.tara.poster

import android.graphics.*
import com.adnan.tara.domain.models.CourseCategory
import com.adnan.tara.domain.models.DesignStyle
import com.adnan.tara.domain.models.PlatformType

data class RenderParams(
    val title: String,
    val description: String,
    val headline: String = "EXPERT-LED TRAINING",
    val academyName: String = "TARA MARKETING STUDIO",
    val price: String = "",
    val duration: String = "",
    val ctaText: String = "REGISTER NOW",
    val platform: PlatformType = PlatformType.INSTAGRAM_FEED,
    val designStyle: DesignStyle = DesignStyle.PREMIUM_TECHNOLOGY,
    val category: CourseCategory = CourseCategory.GENERAL,
    val logoBitmap: Bitmap? = null
)

object PosterRenderer {

    fun renderPoster(params: RenderParams): Bitmap {
        val width = params.platform.recommendedWidth
        val height = params.platform.recommendedHeight

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Render background
        BackgroundEngine.renderBackground(canvas, width, height, params.designStyle, params.category)

        // 2. Text & Content Colors
        val (titleColor, descColor, accentColor, badgeBgColor) = when (params.designStyle) {
            DesignStyle.PREMIUM_TECHNOLOGY -> Quadruple(Color.WHITE, Color.parseColor("#94A3B8"), Color.parseColor("#3B82F6"), Color.parseColor("#1E3A8A"))
            DesignStyle.MODERN_GRADIENT -> Quadruple(Color.WHITE, Color.parseColor("#F1F5F9"), Color.parseColor("#F43F5E"), Color.parseColor("#881337"))
            DesignStyle.PROFESSIONAL_CORPORATE -> Quadruple(Color.parseColor("#0F172A"), Color.parseColor("#475569"), Color.parseColor("#2563EB"), Color.parseColor("#DBEAFE"))
            DesignStyle.CREATIVE_3D -> Quadruple(Color.WHITE, Color.parseColor("#CBD5E1"), Color.parseColor("#06B6D4"), Color.parseColor("#155E75"))
        }

        // Layout Geometry Ratios
        val marginX = width * 0.08f
        val marginY = height * 0.06f

        // 3. Top Header: Academy Name & Logo
        val headerY = marginY + 40f
        if (params.logoBitmap != null) {
            val logoSize = height * 0.06f
            val logoRect = RectF(marginX, marginY, marginX + logoSize, marginY + logoSize)
            canvas.drawBitmap(params.logoBitmap, null, logoRect, null)
            val academyBounds = RectF(marginX + logoSize + 20f, marginY, width - marginX, marginY + logoSize)
            TypographyEngine.drawTextInBounds(canvas, params.academyName.uppercase(), academyBounds, 32f, titleColor, isBold = true, alignment = Paint.Align.LEFT)
        } else {
            val academyBounds = RectF(marginX, marginY, width - marginX, marginY + 60f)
            TypographyEngine.drawTextInBounds(canvas, params.academyName.uppercase(), academyBounds, 36f, titleColor, isBold = true, alignment = Paint.Align.CENTER)
        }

        // 4. Promotional Headline Badge
        val badgeY = headerY + 70f
        TypographyEngine.drawBadge(
            canvas = canvas,
            text = params.headline.uppercase(),
            centerX = width / 2f,
            centerY = badgeY,
            bgColor = badgeBgColor,
            textColor = if (params.designStyle == DesignStyle.PROFESSIONAL_CORPORATE) Color.parseColor("#1E40AF") else Color.WHITE,
            fontSize = width * 0.024f
        )

        // 5. Main Course Title
        val titleTop = badgeY + 60f
        val titleHeight = height * 0.25f
        val titleBounds = RectF(marginX, titleTop, width - marginX, titleTop + titleHeight)
        val titleFontSize = width * 0.075f
        TypographyEngine.drawTextInBounds(
            canvas = canvas,
            text = params.title,
            bounds = titleBounds,
            maxFontSize = titleFontSize,
            textColor = titleColor,
            isBold = true,
            alignment = Paint.Align.CENTER,
            hasShadow = params.designStyle != DesignStyle.PROFESSIONAL_CORPORATE,
            maxLines = 3
        )

        // 6. Course Description
        val descTop = titleTop + titleHeight + 10f
        val descHeight = height * 0.20f
        val descBounds = RectF(marginX, descTop, width - marginX, descTop + descHeight)
        TypographyEngine.drawTextInBounds(
            canvas = canvas,
            text = params.description,
            bounds = descBounds,
            maxFontSize = width * 0.034f,
            textColor = descColor,
            isBold = false,
            alignment = Paint.Align.CENTER,
            maxLines = 4
        )

        // 7. Spec Cards (Price & Duration Badges)
        if (params.price.isNotBlank() || params.duration.isNotBlank()) {
            val specY = descTop + descHeight + 20f
            val specText = listOfNotNull(
                params.duration.takeIf { it.isNotBlank() }?.let { "⏱ $it" },
                params.price.takeIf { it.isNotBlank() }?.let { "🏷 $it" }
            ).joinToString("   •   ")

            val specBounds = RectF(marginX, specY, width - marginX, specY + 50f)
            TypographyEngine.drawTextInBounds(
                canvas = canvas,
                text = specText,
                bounds = specBounds,
                maxFontSize = width * 0.032f,
                textColor = accentColor,
                isBold = true,
                alignment = Paint.Align.CENTER
            )
        }

        // 8. Call To Action (CTA) Button
        val ctaWidth = width * 0.70f
        val ctaHeight = height * 0.075f
        val ctaLeft = (width - ctaWidth) / 2f
        val ctaTop = height - marginY - ctaHeight - 40f
        val ctaRect = RectF(ctaLeft, ctaTop, ctaLeft + ctaWidth, ctaTop + ctaHeight)

        TypographyEngine.drawCTAButton(canvas, params.ctaText.uppercase(), ctaRect, params.designStyle)

        // 9. Website / Footer bar at bottom
        val footerY = ctaTop + ctaHeight + 35f
        val footerBounds = RectF(marginX, footerY, width - marginX, height - marginY)
        TypographyEngine.drawTextInBounds(
            canvas = canvas,
            text = "WWW.VIDYOTHINI.COM",
            bounds = footerBounds,
            maxFontSize = width * 0.024f,
            textColor = descColor,
            isBold = false,
            alignment = Paint.Align.CENTER
        )

        return bitmap
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
