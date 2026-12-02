package com.adnan.tara.poster

import com.adnan.tara.data.dao.PosterDao
import com.adnan.tara.data.entities.CourseEntity
import com.adnan.tara.data.entities.PosterEntity
import com.adnan.tara.domain.models.CourseCategory
import com.adnan.tara.domain.models.DesignStyle
import com.adnan.tara.domain.models.PlatformType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PosterEngine {

    suspend fun generateFourPostersForCourse(
        course: CourseEntity,
        selectedPlatforms: List<PlatformType>,
        posterDao: PosterDao,
        assetManager: AssetManager,
        academyNameOverride: String? = null
    ): List<PosterEntity> = withContext(Dispatchers.IO) {

        val category = CourseCategory.fromText("${course.title} ${course.description}")
        val academy = academyNameOverride?.ifBlank { null }
            ?: course.academyName.ifBlank { null }
            ?: "TARA MARKETING STUDIO"

        val logoBitmap = assetManager.getSavedLogo()
        val createdPosters = mutableListOf<PosterEntity>()

        val headlines = mapOf(
            DesignStyle.PREMIUM_TECHNOLOGY to "ADVANCED INDUSTRY TRAINING",
            DesignStyle.MODERN_GRADIENT to "LIMITED TIME ENROLLMENT",
            DesignStyle.PROFESSIONAL_CORPORATE to "EXPERT-LED CERTIFICATION",
            DesignStyle.CREATIVE_3D to "FUTURE-READY SKILLS"
        )

        val styles = listOf(
            DesignStyle.PREMIUM_TECHNOLOGY,
            DesignStyle.MODERN_GRADIENT,
            DesignStyle.PROFESSIONAL_CORPORATE,
            DesignStyle.CREATIVE_3D
        )

        // For each platform selected (default to Instagram Feed 4:5 if empty)
        val targetPlatforms = if (selectedPlatforms.isNotEmpty()) selectedPlatforms else listOf(PlatformType.INSTAGRAM_FEED)

        for (platform in targetPlatforms) {
            for (style in styles) {
                val params = RenderParams(
                    title = course.title,
                    description = course.shortDescription.ifBlank { course.description },
                    headline = headlines[style] ?: "SPECIAL OFFER",
                    academyName = academy,
                    price = course.price,
                    duration = course.duration,
                    ctaText = "REGISTER NOW",
                    platform = platform,
                    designStyle = style,
                    category = category,
                    logoBitmap = logoBitmap
                )

                val bitmap = PosterRenderer.renderPoster(params)
                val filename = "poster_${course.id}_${platform.name}_${style.name}_${System.currentTimeMillis()}"
                val savedPath = assetManager.savePosterBitmap(bitmap, filename)

                val entity = PosterEntity(
                    courseId = course.id,
                    courseTitle = course.title,
                    academyName = academy,
                    platform = platform.name,
                    aspectWidth = platform.aspectWidth,
                    aspectHeight = platform.aspectHeight,
                    designStyle = style.name,
                    imagePath = savedPath,
                    headlineText = params.headline,
                    mainTitleText = params.title,
                    descriptionText = params.description,
                    ctaText = params.ctaText,
                    priceText = course.price,
                    durationText = course.duration
                )

                val insertedId = posterDao.insertPoster(entity)
                createdPosters.add(entity.copy(id = insertedId))
            }
        }

        return@withContext createdPosters
    }
}
