package com.tara.ai.data.model

data class Course(
    val id: String,
    val title: String,
    val description: String,
    val url: String,
    val thumbnail: String,
    val price: String,
    val category: String,
    val selected: Boolean = false
)

data class Platform(
    val id: String,
    val name: String,
    val dimensions: String,
    val aspectRatio: String,
    val iconRes: String,
    val selected: Boolean = false
)

data class CreativeConcept(
    val id: String,
    val title: String,
    val description: String,
    val type: ConceptType,
    val selected: Boolean = true
)

enum class ConceptType {
    PROBLEM_FOCUSED,
    BENEFITS_FOCUSED,
    SKILLS_FOCUSED,
    ENROLLMENT_FOCUSED
}

data class GenerationStage(
    val id: Int,
    val title: String,
    val description: String,
    val status: StageStatus = StageStatus.PENDING
)

enum class StageStatus {
    PENDING,
    RUNNING,
    COMPLETED,
    FAILED
}

data class GenerationJob(
    val id: String,
    val courseTitle: String,
    val url: String,
    val platforms: List<String>,
    val concepts: List<String>,
    val status: JobStatus,
    val progress: Float, // 0.0 to 1.0
    val stages: List<GenerationStage>,
    val createdAt: String,
    val error: String? = null
)

enum class JobStatus {
    RUNNING,
    COMPLETED,
    FAILED
}

data class Advertisement(
    val id: String,
    val jobId: String,
    val courseTitle: String,
    val platform: String,
    val conceptTitle: String,
    val imageUrl: String,
    val caption: String,
    val hashtags: List<String>,
    val createdAt: String
)

data class BackendStatus(
    val isConnected: Boolean,
    val address: String,
    val version: String,
    val message: String
)

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val serverAddress: String = "http://192.168.29.17:8000",
    val defaultPlatforms: List<String> = listOf("Instagram Feed", "Instagram Story"),
    val defaultConceptsCount: Int = 4,
    val notificationsEnabled: Boolean = true
)

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

sealed class Resource<out T> {
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(val message: String, val cause: Throwable? = null) : Resource<Nothing>()
    object Loading : Resource<Nothing>()
}
