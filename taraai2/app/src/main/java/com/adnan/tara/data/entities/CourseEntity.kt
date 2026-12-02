package com.adnan.tara.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val websiteUrl: String,
    val courseUrl: String,
    val title: String,
    val description: String,
    val shortDescription: String = "",
    val imageUrl: String = "",
    val price: String = "",
    val duration: String = "",
    val instructor: String = "",
    val topics: String = "",
    val highlights: String = "",
    val registrationUrl: String = "",
    val category: String = "GENERAL",
    val isNew: Boolean = true,
    val lastDetectedAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    val academyName: String = ""
)
