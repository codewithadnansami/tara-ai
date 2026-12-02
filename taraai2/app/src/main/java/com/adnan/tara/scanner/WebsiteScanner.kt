package com.adnan.tara.scanner

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import org.jsoup.Jsoup
import java.net.URI

data class ScanProgress(
    val status: String = "Initializing scanner...",
    val currentUrl: String = "",
    val pagesDiscovered: Int = 0,
    val coursesExtracted: Int = 0,
    val failedPages: Int = 0,
    val isFinished: Boolean = false,
    val isJsRequiredError: Boolean = false,
    val courses: List<ExtractedCourse> = emptyList(),
    val errorMessage: String? = null
)

object WebsiteScanner {

    private const val USER_AGENT = "Mozilla/5.0 (Linux; Android 10; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"

    fun scanWebsite(rawUrl: String): Flow<ScanProgress> = flow {
        var normalizedUrl = rawUrl.trim()
        if (!normalizedUrl.startsWith("http://") && !normalizedUrl.startsWith("https://")) {
            normalizedUrl = "https://$normalizedUrl"
        }

        emit(ScanProgress(status = "Connecting to $normalizedUrl...", currentUrl = normalizedUrl))

        try {
            val baseUri = URI(normalizedUrl)
            val host = baseUri.host ?: normalizedUrl

            val response = Jsoup.connect(normalizedUrl)
                .userAgent(USER_AGENT)
                .timeout(15000)
                .followRedirects(true)
                .ignoreHttpErrors(true)
                .execute()

            val doc = response.parse()

            // JS-rendered website detection check
            val scripts = doc.select("script")
            val bodyText = doc.body()?.text() ?: ""
            val courseCards = doc.select(".course, .course-card, .course-item, [class*=course], [id*=course], a[href*=course], a[href*=student]")

            val isJsDominated = (scripts.size > 5 && bodyText.length < 300 && courseCards.isEmpty())

            if (isJsDominated) {
                emit(
                    ScanProgress(
                        status = "Website uses client-side JavaScript rendering.",
                        currentUrl = normalizedUrl,
                        pagesDiscovered = 1,
                        coursesExtracted = 0,
                        isFinished = true,
                        isJsRequiredError = true,
                        errorMessage = "This website is dynamically rendered via JavaScript. Static course content could not be parsed directly."
                    )
                )
                return@flow
            }

            // Extract course from root page if it is directly a course page
            val extractedList = mutableListOf<ExtractedCourse>()
            var pagesDiscovered = 1
            var failedPages = 0

            val mainPageCourse = CourseExtractor.extractCourseFromPage(doc, normalizedUrl, normalizedUrl)
            if (mainPageCourse != null && mainPageCourse.title.isNotBlank()) {
                extractedList.add(mainPageCourse)
                emit(
                    ScanProgress(
                        status = "Found primary course: ${mainPageCourse.title}",
                        currentUrl = normalizedUrl,
                        pagesDiscovered = pagesDiscovered,
                        coursesExtracted = extractedList.size,
                        courses = ArrayList(extractedList)
                    )
                )
            }

            // Discover sub-page course URLs
            val links = doc.select("a[href]")
            val courseUrls = mutableSetOf<String>()

            for (i in 0 until links.size) {
                val link = links.get(i)
                val href = link.attr("abs:href")
                if (href.isBlank()) continue

                val lowerHref = href.lowercase()
                if (lowerHref.contains("/course") || lowerHref.contains("/student") ||
                    lowerHref.contains("/program") || lowerHref.contains("/training") ||
                    lowerHref.contains("/learn") || lowerHref.contains("/class") ||
                    lowerHref.contains("/bootcamp") || lowerHref.contains("/subject")
                ) {
                    if (href != normalizedUrl && href.contains(host)) {
                        courseUrls.add(href)
                    }
                }
            }

            pagesDiscovered += courseUrls.size

            emit(
                ScanProgress(
                    status = "Discovered ${courseUrls.size} course page link(s)... Scanning pages...",
                    currentUrl = normalizedUrl,
                    pagesDiscovered = pagesDiscovered,
                    coursesExtracted = extractedList.size,
                    courses = ArrayList(extractedList)
                )
            )

            // Visit discovered course pages
            val maxPagesToVisit = 10
            for (url in courseUrls.take(maxPagesToVisit)) {
                emit(
                    ScanProgress(
                        status = "Extracting course details from: $url",
                        currentUrl = url,
                        pagesDiscovered = pagesDiscovered,
                        coursesExtracted = extractedList.size,
                        failedPages = failedPages,
                        courses = ArrayList(extractedList)
                    )
                )

                try {
                    val subDoc = Jsoup.connect(url)
                        .userAgent(USER_AGENT)
                        .timeout(10000)
                        .followRedirects(true)
                        .ignoreHttpErrors(true)
                        .get()

                    val subCourse = CourseExtractor.extractCourseFromPage(subDoc, url, normalizedUrl)
                    if (subCourse != null && subCourse.title.isNotBlank() && extractedList.none { it.courseUrl == subCourse.courseUrl || it.title == subCourse.title }) {
                        extractedList.add(subCourse)
                    }
                } catch (e: Exception) {
                    failedPages++
                }
            }

            emit(
                ScanProgress(
                    status = "Scan completed! Discovered ${extractedList.size} course(s).",
                    currentUrl = normalizedUrl,
                    pagesDiscovered = pagesDiscovered,
                    coursesExtracted = extractedList.size,
                    failedPages = failedPages,
                    isFinished = true,
                    courses = extractedList
                )
            )

        } catch (e: Exception) {
            emit(
                ScanProgress(
                    status = "Scan failed: ${e.localizedMessage}",
                    currentUrl = normalizedUrl,
                    isFinished = true,
                    errorMessage = e.localizedMessage ?: "Failed to connect to website."
                )
            )
        }
    }.flowOn(Dispatchers.IO)
}
