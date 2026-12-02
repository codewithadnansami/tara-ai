package com.adnan.tara.data.repository

import android.graphics.Bitmap
import com.adnan.tara.data.database.AppDatabase
import com.adnan.tara.data.entities.*
import com.adnan.tara.domain.models.CourseCategory
import com.adnan.tara.domain.models.DesignStyle
import com.adnan.tara.domain.models.PlatformType
import com.adnan.tara.poster.AssetManager
import com.adnan.tara.poster.PosterEngine
import com.adnan.tara.poster.PosterRenderer
import com.adnan.tara.poster.RenderParams
import com.adnan.tara.scanner.NewCourseDetector
import com.adnan.tara.scanner.ScanProgress
import com.adnan.tara.scanner.WebsiteScanner
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.File

class MarketingRepository(
    private val database: AppDatabase,
    private val assetManager: AssetManager
) {

    val allWebsites: Flow<List<WebsiteEntity>> = database.websiteDao().getAllWebsites()
    val websitesCount: Flow<Int> = database.websiteDao().getWebsitesCount()

    val allCourses: Flow<List<CourseEntity>> = database.courseDao().getAllCourses()
    val newCourses: Flow<List<CourseEntity>> = database.courseDao().getNewCourses()
    val coursesCount: Flow<Int> = database.courseDao().getCoursesCount()
    val newCoursesCount: Flow<Int> = database.courseDao().getNewCoursesCount()

    val allPosters: Flow<List<PosterEntity>> = database.posterDao().getAllPosters()
    val postersCount: Flow<Int> = database.posterDao().getPostersCount()

    val allAssets: Flow<List<AssetEntity>> = database.assetDao().getAllAssets()
    val allLogs: Flow<List<AutomationLogEntity>> = database.automationLogDao().getAllLogs()

    fun scanWebsiteAndSave(url: String): Flow<ScanProgress> = flow {
        WebsiteScanner.scanWebsite(url).collect { progress ->
            emit(progress)
            if (progress.isFinished && progress.courses.isNotEmpty()) {
                // Save/update website entity
                val website = database.websiteDao().getWebsiteByUrl(url) ?: WebsiteEntity(
                    url = url,
                    title = progress.courses.firstOrNull()?.academyName?.ifBlank { url } ?: url,
                    lastScannedAt = System.currentTimeMillis(),
                    coursesCount = progress.courses.size
                )

                val websiteId = database.websiteDao().insertWebsite(
                    website.copy(
                        lastScannedAt = System.currentTimeMillis(),
                        coursesCount = progress.courses.size
                    )
                )

                // Process & detect new courses
                NewCourseDetector.detectAndProcessCourses(
                    extracted = progress.courses,
                    websiteUrl = url,
                    courseDao = database.courseDao()
                )
            }
        }
    }

    suspend fun generatePostersForCourse(
        course: CourseEntity,
        platforms: List<PlatformType>
    ): List<PosterEntity> {
        return PosterEngine.generateFourPostersForCourse(
            course = course,
            selectedPlatforms = platforms,
            posterDao = database.posterDao(),
            assetManager = assetManager
        )
    }

    suspend fun updateSinglePoster(
        poster: PosterEntity,
        newHeadline: String,
        newTitle: String,
        newDescription: String,
        newCta: String,
        newPrice: String,
        newDuration: String,
        newStyle: DesignStyle
    ): PosterEntity {
        val platform = try {
            PlatformType.valueOf(poster.platform)
        } catch (_: Exception) { PlatformType.INSTAGRAM_FEED }

        val category = CourseCategory.fromText("$newTitle $newDescription")
        val params = RenderParams(
            title = newTitle,
            description = newDescription,
            headline = newHeadline,
            academyName = poster.academyName.ifBlank { "TARA MARKETING STUDIO" },
            price = newPrice,
            duration = newDuration,
            ctaText = newCta,
            platform = platform,
            designStyle = newStyle,
            category = category,
            logoBitmap = assetManager.getSavedLogo()
        )

        val bitmap = PosterRenderer.renderPoster(params)
        val filename = "poster_edited_${poster.id}_${System.currentTimeMillis()}"
        val newSavedPath = assetManager.savePosterBitmap(bitmap, filename)

        val updated = poster.copy(
            headlineText = newHeadline,
            mainTitleText = newTitle,
            descriptionText = newDescription,
            ctaText = newCta,
            priceText = newPrice,
            durationText = newDuration,
            designStyle = newStyle.name,
            imagePath = newSavedPath
        )

        database.posterDao().updatePoster(updated)
        return updated
    }

    suspend fun markCourseAsSeen(courseId: Long) {
        database.courseDao().markCourseAsSeen(courseId)
    }

    suspend fun deletePoster(poster: PosterEntity) {
        database.posterDao().deletePoster(poster)
        try {
            val file = File(poster.imagePath)
            if (file.exists()) file.delete()
        } catch (_: Exception) {}
    }

    suspend fun deleteCourse(course: CourseEntity) {
        database.courseDao().deleteCourse(course)
    }

    suspend fun insertCustomAsset(asset: AssetEntity): Long {
        return database.assetDao().insertAsset(asset)
    }

    suspend fun saveCustomAcademyLogo(bitmap: Bitmap): String {
        return assetManager.saveCustomLogo(bitmap)
    }

    suspend fun getCourseById(id: Long): CourseEntity? {
        return database.courseDao().getCourseById(id)
    }

    suspend fun getPosterById(id: Long): PosterEntity? {
        return database.posterDao().getPosterById(id)
    }

    suspend fun logAutomationRun(
        websiteUrl: String,
        status: String,
        coursesFound: Int,
        newFound: Int,
        postersGen: Int,
        msg: String
    ) {
        database.automationLogDao().insertLog(
            AutomationLogEntity(
                websiteUrl = websiteUrl,
                status = status,
                coursesFound = coursesFound,
                newCoursesFound = newFound,
                postersGenerated = postersGen,
                message = msg
            )
        )
    }
}
