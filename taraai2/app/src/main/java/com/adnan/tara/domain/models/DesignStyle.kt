package com.adnan.tara.domain.models

enum class DesignStyle(
    val title: String,
    val description: String,
    val primaryColorHex: String,
    val secondaryColorHex: String
) {
    PREMIUM_TECHNOLOGY(
        "Premium Technology",
        "Dark navy theme with electric blue lighting, scientific motifs, & strong tech typography",
        "#0A0E1A",
        "#3B82F6"
    ),
    MODERN_GRADIENT(
        "Modern Gradient",
        "Vibrant gradient backgrounds, smooth color transitions, & promotional badge shapes",
        "#8B5CF6",
        "#EC4899"
    ),
    PROFESSIONAL_CORPORATE(
        "Professional Corporate",
        "Clean light editorial layout, crisp typography hierarchy, & structured highlights",
        "#F8FAFC",
        "#1E293B"
    ),
    CREATIVE_3D(
        "Creative 3D",
        "Glassmorphism cards, 3D abstract shapes, neon glow effects, & floating elements",
        "#0F172A",
        "#06B6D4"
    )
}
