package com.adnan.tara.domain.models

enum class CourseCategory(val displayName: String) {
    PROGRAMMING("Programming & Tech"),
    SCIENCE("Science & Engineering"),
    BUSINESS("Business & Marketing"),
    MEDICAL("Medical & Healthcare"),
    DESIGN("Design & Creative"),
    GENERAL("General Education");

    companion object {
        fun fromText(text: String): CourseCategory {
            val lower = text.lowercase()
            return when {
                lower.contains("code") || lower.contains("python") || lower.contains("java") || lower.contains("tech") || lower.contains("software") || lower.contains("dev") || lower.contains("comput") || lower.contains("data") -> PROGRAMMING
                lower.contains("physic") || lower.contains("quantum") || lower.contains("chem") || lower.contains("math") || lower.contains("bio") || lower.contains("science") || lower.contains("material") || lower.contains("espresso") -> SCIENCE
                lower.contains("market") || lower.contains("busines") || lower.contains("finance") || lower.contains("management") || lower.contains("sales") || lower.contains("seo") -> BUSINESS
                lower.contains("med") || lower.contains("health") || lower.contains("doctor") || lower.contains("clinical") || lower.contains("nurs") -> MEDICAL
                lower.contains("design") || lower.contains("art") || lower.contains("photo") || lower.contains("ui") || lower.contains("ux") -> DESIGN
                else -> GENERAL
            }
        }
    }
}
