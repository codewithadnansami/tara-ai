package com.adnan.tara.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assets")
data class AssetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val category: String,
    val filePath: String = "",
    val colorHex: String = "",
    val secondaryColorHex: String = "",
    val isCustom: Boolean = false,
    val isBundled: Boolean = true,
    val tags: String = ""
)
