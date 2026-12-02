package com.adnan.tara.data.dao

import androidx.room.*
import com.adnan.tara.data.entities.PosterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PosterDao {
    @Query("SELECT * FROM posters ORDER BY createdAt DESC")
    fun getAllPosters(): Flow<List<PosterEntity>>

    @Query("SELECT * FROM posters WHERE courseId = :courseId ORDER BY createdAt DESC")
    fun getPostersForCourse(courseId: Long): Flow<List<PosterEntity>>

    @Query("SELECT * FROM posters WHERE id = :id LIMIT 1")
    suspend fun getPosterById(id: Long): PosterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoster(poster: PosterEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosters(posters: List<PosterEntity>): List<Long>

    @Update
    suspend fun updatePoster(poster: PosterEntity)

    @Delete
    suspend fun deletePoster(poster: PosterEntity)

    @Query("SELECT COUNT(*) FROM posters")
    fun getPostersCount(): Flow<Int>
}
