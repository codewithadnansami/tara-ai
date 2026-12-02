package com.adnan.tara.domain.models

enum class PlatformType(
    val displayName: String,
    val aspectWidth: Int,
    val aspectHeight: Int,
    val recommendedWidth: Int,
    val recommendedHeight: Int,
    val description: String
) {
    INSTAGRAM_FEED("Instagram Feed (4:5)", 4, 5, 1080, 1350, "Portrait feed post"),
    INSTAGRAM_SQUARE("Instagram Square (1:1)", 1, 1, 1080, 1080, "Classic square post"),
    INSTAGRAM_STORY("Instagram Story (9:16)", 9, 16, 1080, 1920, "Full screen story / reel"),
    FACEBOOK_FEED("Facebook Feed (4:5)", 4, 5, 1080, 1350, "Standard FB feed post"),
    LINKEDIN_FEED("LinkedIn Feed (4:5)", 4, 5, 1080, 1350, "Professional feed graphic"),
    WHATSAPP_STATUS("WhatsApp Status (9:16)", 9, 16, 1080, 1920, "Status update poster"),
    WHATSAPP_SHARE("WhatsApp Shareable (4:5)", 4, 5, 1080, 1350, "Chat attachment poster"),
    YOUTUBE_COMMUNITY("YouTube Community (1:1)", 1, 1, 1080, 1080, "Community post image"),
    YOUTUBE_THUMBNAIL("YouTube Thumbnail (16:9)", 16, 9, 1920, 1080, "Video cover thumbnail")
}
