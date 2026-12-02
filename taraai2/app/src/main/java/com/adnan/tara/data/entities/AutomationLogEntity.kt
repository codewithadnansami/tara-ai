package com.adnan.tara.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "automation_logs")
data class AutomationLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val websiteUrl: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String,
    val coursesFound: Int,
    val newCoursesFound: Int,
    val postersGenerated: Int,
    val message: String
)
