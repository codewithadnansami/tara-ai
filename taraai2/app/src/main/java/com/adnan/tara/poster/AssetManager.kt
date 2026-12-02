package com.adnan.tara.poster

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.adnan.tara.data.entities.AssetEntity
import java.io.File
import java.io.FileOutputStream

class AssetManager(private val context: Context) {

    private val logoDir: File by lazy {
        File(context.filesDir, "logos").apply { if (!exists()) mkdirs() }
    }

    private val postersDir: File by lazy {
        File(context.filesDir, "posters").apply { if (!exists()) mkdirs() }
    }

    fun savePosterBitmap(bitmap: Bitmap, filename: String): String {
        val file = File(postersDir, "$filename.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return file.absolutePath
    }

    fun saveCustomLogo(bitmap: Bitmap): String {
        val file = File(logoDir, "academy_logo.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return file.absolutePath
    }

    fun getSavedLogo(): Bitmap? {
        val file = File(logoDir, "academy_logo.png")
        return if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
    }

    fun getBundledGradients(): List<AssetEntity> {
        return listOf(
            AssetEntity(name = "Electric Ocean", category = "GRADIENTS", colorHex = "#0F172A", secondaryColorHex = "#3B82F6"),
            AssetEntity(name = "Neon Sunset", category = "GRADIENTS", colorHex = "#7C3AED", secondaryColorHex = "#EC4899"),
            AssetEntity(name = "Emerald Deep", category = "GRADIENTS", colorHex = "#064E3B", secondaryColorHex = "#10B981"),
            AssetEntity(name = "Cyber Purple", category = "GRADIENTS", colorHex = "#2E1065", secondaryColorHex = "#A855F7"),
            AssetEntity(name = "Midnight Gold", category = "GRADIENTS", colorHex = "#172554", secondaryColorHex = "#EAB308")
        )
    }

    fun getBundledSolids(): List<AssetEntity> {
        return listOf(
            AssetEntity(name = "Dark Navy", category = "SOLIDS", colorHex = "#0A0E1A"),
            AssetEntity(name = "Deep Slate", category = "SOLIDS", colorHex = "#0F172A"),
            AssetEntity(name = "Pure White", category = "SOLIDS", colorHex = "#FFFFFF"),
            AssetEntity(name = "Soft Slate", category = "SOLIDS", colorHex = "#F8FAFC"),
            AssetEntity(name = "Midnight Blue", category = "SOLIDS", colorHex = "#1E293B")
        )
    }
}
