package com.adnan.tara.automation

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import com.adnan.tara.TaraApplication
import com.adnan.tara.domain.models.PlatformType
import com.adnan.tara.scanner.WebsiteScanner
import kotlinx.coroutines.flow.lastOrNull

class DailyWorker(
    private val appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): ListenableWorker.Result {
        val prefs = appContext.getSharedPreferences("tara_autopilot_prefs", Context.MODE_PRIVATE)
        val isEnabled = prefs.getBoolean("is_enabled", false)
        val websiteUrl = prefs.getString("website_url", "") ?: ""
        val mode = prefs.getString("mode", "NEW_COURSE_MODE") ?: "NEW_COURSE_MODE"

        if (!isEnabled || websiteUrl.isBlank()) {
            return ListenableWorker.Result.success()
        }

        val app = appContext.applicationContext as TaraApplication
        val repo = app.repository

        try {
            val lastResult = WebsiteScanner.scanWebsite(websiteUrl).lastOrNull()
            val coursesExtracted = lastResult?.courses ?: emptyList()
            val extractedCount = coursesExtracted.size

            if (coursesExtracted.isEmpty()) {
                repo.logAutomationRun(websiteUrl, "FAILED", 0, 0, 0, "No courses found on website or network error.")
                return ListenableWorker.Result.retry()
            }

            val diffResult = com.adnan.tara.scanner.NewCourseDetector.detectAndProcessCourses(
                extracted = coursesExtracted,
                websiteUrl = websiteUrl,
                courseDao = app.database.courseDao()
            )
            val newCount = diffResult.newCourses.size

            val targetCourse = when (mode) {
                "NEW_COURSE_MODE" -> diffResult.newCourses.firstOrNull() ?: diffResult.unchangedCourses.firstOrNull()
                else -> diffResult.newCourses.firstOrNull() ?: diffResult.unchangedCourses.firstOrNull()
            }

            if (targetCourse != null) {
                val generatedPosters = repo.generatePostersForCourse(
                    course = targetCourse,
                    platforms = listOf(PlatformType.INSTAGRAM_FEED, PlatformType.WHATSAPP_STATUS)
                )

                repo.logAutomationRun(
                    websiteUrl = websiteUrl,
                    status = "SUCCESS",
                    coursesFound = extractedCount,
                    newFound = newCount,
                    postersGen = generatedPosters.size,
                    msg = "Generated ${generatedPosters.size} poster(s) for '${targetCourse.title}'"
                )

                sendNotification(
                    title = "Tara Auto-Pilot Active",
                    content = "Generated ${generatedPosters.size} new posters for '${targetCourse.title}'"
                )
            } else {
                repo.logAutomationRun(websiteUrl, "SUCCESS", extractedCount, 0, 0, "Scan finished. No new course posters generated.")
            }

            return ListenableWorker.Result.success()

        } catch (e: Exception) {
            repo.logAutomationRun(websiteUrl, "ERROR", 0, 0, 0, "Auto-pilot exception: ${e.localizedMessage}")
            return ListenableWorker.Result.retry()
        }
    }

    @SuppressLint("MissingPermission")
    private fun sendNotification(title: String, content: String) {
        try {
            val intent = Intent(appContext, Class.forName("com.adnan.tara.MainActivity"))
            val pendingIntent = PendingIntent.getActivity(
                appContext, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(appContext, TaraApplication.CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(content)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)

            val notificationManager = NotificationManagerCompat.from(appContext)
            notificationManager.notify(1001, builder.build())
        } catch (_: Exception) {
        }
    }
}
