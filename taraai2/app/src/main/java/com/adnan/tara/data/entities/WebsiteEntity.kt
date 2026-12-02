package com.adnan.tara.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "websites")
data class WebsiteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val url: String,
    val title: String,
    val lastScannedAt: Long,
    val coursesCount: Int,
    val isAutoPilotEnabled: Boolean = false
)
