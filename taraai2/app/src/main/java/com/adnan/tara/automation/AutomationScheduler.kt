package com.adnan.tara.automation

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object AutomationScheduler {

    private const val WORK_NAME = "tara_daily_autopilot_work"

    fun scheduleDailyAutomation(context: Context, websiteUrl: String, mode: String) {
        val prefs = context.getSharedPreferences("tara_autopilot_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean("is_enabled", true)
            .putString("website_url", websiteUrl)
            .putString("mode", mode)
            .apply()

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val workRequest = PeriodicWorkRequestBuilder<DailyWorker>(24, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }

    fun cancelAutomation(context: Context) {
        val prefs = context.getSharedPreferences("tara_autopilot_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("is_enabled", false).apply()

        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}
