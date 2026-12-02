package com.adnan.tara.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.adnan.tara.data.dao.AssetDao
import com.adnan.tara.data.dao.AutomationLogDao
import com.adnan.tara.data.dao.CourseDao
import com.adnan.tara.data.dao.PosterDao
import com.adnan.tara.data.dao.WebsiteDao
import com.adnan.tara.data.entities.AssetEntity
import com.adnan.tara.data.entities.AutomationLogEntity
import com.adnan.tara.data.entities.CourseEntity
import com.adnan.tara.data.entities.PosterEntity
import com.adnan.tara.data.entities.WebsiteEntity

@Database(
    entities = [
        WebsiteEntity::class,
        CourseEntity::class,
        PosterEntity::class,
        AssetEntity::class,
        AutomationLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun websiteDao(): WebsiteDao
    abstract fun courseDao(): CourseDao
    abstract fun posterDao(): PosterDao
    abstract fun assetDao(): AssetDao
    abstract fun automationLogDao(): AutomationLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            val tempInstance = INSTANCE
            if (tempInstance != null) {
                return tempInstance
            }
            synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tara_marketing_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                return instance
            }
        }
    }
}
