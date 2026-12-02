package com.adnan.tara.scanner

import com.adnan.tara.data.dao.CourseDao
import com.adnan.tara.data.entities.CourseEntity

data class CourseDiffResult(
    val newCourses: List<CourseEntity>,
    val updatedCourses: List<CourseEntity>,
    val unchangedCourses: List<CourseEntity>
)

object NewCourseDetector {

    suspend fun detectAndProcessCourses(
        extracted: List<ExtractedCourse>,
        websiteUrl: String,
        courseDao: CourseDao
    ): CourseDiffResult {
        val newCourses = mutableListOf<CourseEntity>()
        val updatedCourses = mutableListOf<CourseEntity>()
        val unchangedCourses = mutableListOf<CourseEntity>()

        for (item in extracted) {
            val existing = courseDao.getCourseByUrl(item.courseUrl)
            if (existing == null) {
                val entity = CourseEntity(
                    websiteUrl = websiteUrl,
                    courseUrl = item.courseUrl,
                    title = item.title,
                    description = item.description,
                    shortDescription = item.shortDescription,
                    imageUrl = item.imageUrl,
                    price = item.price,
                    duration = item.duration,
                    instructor = item.instructor,
                    topics = item.topics.joinToString(" | "),
                    highlights = item.highlights.joinToString(" | "),
                    registrationUrl = item.registrationUrl,
                    category = item.category.name,
                    isNew = true,
                    academyName = item.academyName
                )
                newCourses.add(entity)
            } else {
                val isChanged = existing.title != item.title ||
                        existing.price != item.price ||
                        existing.description != item.description ||
                        existing.duration != item.duration

                val updatedEntity = existing.copy(
                    title = item.title,
                    description = item.description,
                    shortDescription = item.shortDescription,
                    price = item.price,
                    duration = item.duration,
                    instructor = item.instructor,
                    topics = item.topics.joinToString(" | "),
                    highlights = item.highlights.joinToString(" | "),
                    category = item.category.name,
                    academyName = item.academyName,
                    lastDetectedAt = System.currentTimeMillis()
                )

                if (isChanged) {
                    updatedCourses.add(updatedEntity)
                } else {
                    unchangedCourses.add(updatedEntity)
                }
            }
        }

        if (newCourses.isNotEmpty()) {
            courseDao.insertCourses(newCourses)
        }
        if (updatedCourses.isNotEmpty()) {
            courseDao.insertCourses(updatedCourses)
        }

        return CourseDiffResult(
            newCourses = newCourses,
            updatedCourses = updatedCourses,
            unchangedCourses = unchangedCourses
        )
    }
}
