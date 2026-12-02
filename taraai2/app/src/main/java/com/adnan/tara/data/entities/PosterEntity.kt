package com.adnan.tara.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posters")
data class PosterEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val courseId: Long,
    val courseTitle: String,
    val academyName: String = "",
    val platform: String,
    val aspectWidth: Int,
    val aspectHeight: Int,
    val designStyle: String,
    val imagePath: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val headlineText: String = "",
    val mainTitleText: String = "",
    val descriptionText: String = "",
    val ctaText: String = "REGISTER NOW",
    val priceText: String = "",
    val durationText: String = ""
)
