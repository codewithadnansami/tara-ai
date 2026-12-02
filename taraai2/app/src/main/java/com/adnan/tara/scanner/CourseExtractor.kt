package com.adnan.tara.scanner

import com.adnan.tara.domain.models.CourseCategory
import org.jsoup.nodes.Document
import org.json.JSONObject

data class ExtractedCourse(
    val title: String,
    val description: String,
    val shortDescription: String = "",
    val courseUrl: String,
    val websiteUrl: String,
    val imageUrl: String = "",
    val price: String = "",
    val duration: String = "",
    val instructor: String = "",
    val topics: List<String> = emptyList(),
    val highlights: List<String> = emptyList(),
    val registrationUrl: String = "",
    val category: CourseCategory = CourseCategory.GENERAL,
    val academyName: String = ""
)

object CourseExtractor {

    fun extractCourseFromPage(doc: Document, pageUrl: String, baseUrl: String): ExtractedCourse? {
        val siteNameFromOg = doc.select("meta[property=og:site_name]").attr("content")
        val siteNameFromTitle = doc.select("title").text().split("|", "-").firstOrNull()?.trim() ?: ""
        val siteName = if (siteNameFromOg.isNotBlank()) siteNameFromOg else siteNameFromTitle

        // Strategy 1: Schema.org JSON-LD
        var jsonLdCourse: ExtractedCourse? = null
        try {
            val scripts = doc.select("script[type=application/ld+json]")
            for (i in 0 until scripts.size) {
                val script = scripts.get(i)
                val jsonText = script.html()
                if ((jsonText.contains("Course") || jsonText.contains("EducationalOccupationalProgram")) && jsonLdCourse == null) {
                    jsonLdCourse = parseJsonLd(jsonText, pageUrl, baseUrl, siteName)
                }
            }
        } catch (_: Exception) {}

        // Strategy 2: Open Graph + Semantic HTML
        val ogTitle = doc.select("meta[property=og:title]").attr("content")
        val metaTitle = doc.select("title").text()
        val h1Title = doc.select("h1").first()?.text() ?: ""
        val title = listOf(ogTitle, h1Title, metaTitle).firstOrNull { it.isNotBlank() } ?: ""

        if (title.isBlank() && jsonLdCourse == null) return null

        val ogDesc = doc.select("meta[property=og:description]").attr("content")
        val metaDesc = doc.select("meta[name=description]").attr("content")
        val pDesc = doc.select(".course-description, .description, .overview, p").take(3).joinToString(" ") { it.text() }
        val description = listOf(ogDesc, metaDesc, pDesc, jsonLdCourse?.description ?: "").firstOrNull { it.isNotBlank() } ?: ""

        val ogImage = doc.select("meta[property=og:image]").attr("content")
        val imgTag = doc.select(".course-banner img, .hero img, img[src*=course]").first()?.attr("abs:src") ?: ""
        val imageUrl = listOf(ogImage, imgTag, jsonLdCourse?.imageUrl ?: "").firstOrNull { it.isNotBlank() } ?: ""

        // Extract price
        val priceText = extractPrice(doc) ?: jsonLdCourse?.price ?: ""
        // Extract duration
        val durationText = extractDuration(doc) ?: jsonLdCourse?.duration ?: ""
        // Extract instructor
        val instructorText = extractInstructor(doc) ?: jsonLdCourse?.instructor ?: ""
        // Extract highlights / syllabus topics
        val highlights = extractHighlights(doc)
        val topics = extractTopics(doc)

        // Extract CTA / Registration Link
        val regLink = doc.select("a[href*=register], a[href*=apply], a[href*=enroll], a.btn-primary").first()?.attr("abs:href") ?: pageUrl

        val finalTitle = (jsonLdCourse?.title?.ifBlank { null } ?: title).cleanText()
        val finalDesc = (jsonLdCourse?.description?.ifBlank { null } ?: description).cleanText()
        val category = CourseCategory.fromText("$finalTitle $finalDesc")

        return ExtractedCourse(
            title = finalTitle,
            description = finalDesc,
            shortDescription = finalDesc.take(150),
            courseUrl = pageUrl,
            websiteUrl = baseUrl,
            imageUrl = imageUrl,
            price = priceText,
            duration = durationText,
            instructor = instructorText,
            topics = if (topics.isNotEmpty()) topics else jsonLdCourse?.topics ?: emptyList(),
            highlights = if (highlights.isNotEmpty()) highlights else jsonLdCourse?.highlights ?: emptyList(),
            registrationUrl = regLink,
            category = category,
            academyName = siteName
        )
    }

    private fun parseJsonLd(jsonText: String, pageUrl: String, baseUrl: String, siteName: String): ExtractedCourse? {
        return try {
            val json = JSONObject(jsonText)
            val type = json.optString("@type")
            if (type.contains("Course") || type.contains("Program")) {
                val name = json.optString("name")
                val desc = json.optString("description")
                val img = json.optString("image")
                val providerObj = json.optJSONObject("provider")
                val provider = providerObj?.optString("name") ?: siteName
                ExtractedCourse(
                    title = name,
                    description = desc,
                    shortDescription = desc.take(150),
                    courseUrl = pageUrl,
                    websiteUrl = baseUrl,
                    imageUrl = img,
                    academyName = provider,
                    category = CourseCategory.fromText("$name $desc")
                )
            } else null
        } catch (_: Exception) { null }
    }

    private fun extractPrice(doc: Document): String? {
        val priceElements = doc.select(".price, [itemprop=price], .course-price, .cost, .fee")
        for (elem in priceElements) {
            val text = elem.text()
            if (text.isNotBlank()) return text
        }
        val pageText = doc.text()
        val priceRegex = Regex("""(₹|Rs\.?|\$|USD)\s?[\d,]+(\.\d{2})?|Free""", RegexOption.IGNORE_CASE)
        val match = priceRegex.find(pageText)
        return match?.value
    }

    private fun extractDuration(doc: Document): String? {
        val durationElem = doc.select(".duration, .course-duration, [itemprop=duration]").first()?.text()
        if (!durationElem.isNullOrBlank()) return durationElem
        val regex = Regex("""\b(\d+)\s*(weeks?|months?|hours?|days?|hrs?|wk)\b""", RegexOption.IGNORE_CASE)
        val match = regex.find(doc.text())
        return match?.value
    }

    private fun extractInstructor(doc: Document): String? {
        val instructor = doc.select(".instructor, .author, .teacher, .trainer, [itemprop=instructor]").first()?.text()
        return instructor?.takeIf { it.isNotBlank() }
    }

    private fun extractHighlights(doc: Document): List<String> {
        val items = doc.select(".highlights li, .features li, .key-takeaways li, .course-highlights li")
        return items.map { it.text().cleanText() }.filter { it.isNotBlank() }.take(5)
    }

    private fun extractTopics(doc: Document): List<String> {
        val items = doc.select(".syllabus li, .topics li, .curriculum li, .what-you-will-learn li")
        return items.map { it.text().cleanText() }.filter { it.isNotBlank() }.take(6)
    }

    private fun String.cleanText(): String {
        return this.replace(Regex("""\s+"""), " ").trim()
    }
}
