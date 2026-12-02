package com.adnan.tara.data.dao

import androidx.room.*
import com.adnan.tara.data.entities.CourseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY lastDetectedAt DESC")
    fun getAllCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE isNew = 1 ORDER BY lastDetectedAt DESC")
    fun getNewCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE websiteUrl = :websiteUrl ORDER BY title ASC")
    fun getCoursesForWebsite(websiteUrl: String): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE courseUrl = :courseUrl LIMIT 1")
    suspend fun getCourseByUrl(courseUrl: String): CourseEntity?

    @Query("SELECT * FROM courses WHERE id = :id LIMIT 1")
    suspend fun getCourseById(id: Long): CourseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<CourseEntity>)

    @Update
    suspend fun updateCourse(course: CourseEntity)

    @Query("UPDATE courses SET isNew = 0 WHERE id = :id")
    suspend fun markCourseAsSeen(id: Long)

    @Delete
    suspend fun deleteCourse(course: CourseEntity)

    @Query("SELECT COUNT(*) FROM courses")
    fun getCoursesCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM courses WHERE isNew = 1")
    fun getNewCoursesCount(): Flow<Int>
}
