package com.adnan.tara

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.adnan.tara.data.database.AppDatabase
import com.adnan.tara.data.repository.MarketingRepository
import com.adnan.tara.poster.AssetManager

class TaraApplication : Application() {

    lateinit var database: AppDatabase
        private set

    lateinit var repository: MarketingRepository
        private set

    lateinit var assetManager: AssetManager
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this

        database = AppDatabase.getDatabase(this)
        assetManager = AssetManager(this)
        repository = MarketingRepository(database, assetManager)

        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Tara Auto-Pilot Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for automatic course detection and poster generation"
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "tara_autopilot_channel"
        lateinit var instance: TaraApplication
            private set
    }
}
