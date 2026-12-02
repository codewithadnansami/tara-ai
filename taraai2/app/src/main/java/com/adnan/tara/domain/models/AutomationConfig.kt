package com.adnan.tara.domain.models

enum class AutoPilotMode(val displayName: String, val description: String) {
    NEW_COURSE_MODE("New Course Mode", "Generate posters automatically when a new course is detected"),
    DAILY_MODE("Daily Mode", "Generate fresh promotional posters every day at configured time"),
    ROTATION_MODE("Rotation Mode", "Automatically rotate through all available courses daily"),
    CUSTOM_MODE("Custom Mode", "Customized scheduling and selection rules")
}

data class AutomationConfig(
    val isEnabled: Boolean = false,
    val websiteUrl: String = "",
    val preferredHour: Int = 9,
    val preferredMinute: Int = 0,
    val selectedPlatforms: List<String> = listOf("INSTAGRAM_FEED", "WHATSAPP_STATUS"),
    val postersPerDay: Int = 4,
    val mode: AutoPilotMode = AutoPilotMode.NEW_COURSE_MODE,
    val selectedStyles: List<String> = listOf("PREMIUM_TECHNOLOGY", "MODERN_GRADIENT", "PROFESSIONAL_CORPORATE", "CREATIVE_3D")
)
