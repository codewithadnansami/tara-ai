package com.adnan.tara.data.dao

import androidx.room.*
import com.adnan.tara.data.entities.WebsiteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WebsiteDao {
    @Query("SELECT * FROM websites ORDER BY lastScannedAt DESC")
    fun getAllWebsites(): Flow<List<WebsiteEntity>>

    @Query("SELECT * FROM websites WHERE url = :url LIMIT 1")
    suspend fun getWebsiteByUrl(url: String): WebsiteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWebsite(website: WebsiteEntity): Long

    @Update
    suspend fun updateWebsite(website: WebsiteEntity)

    @Delete
    suspend fun deleteWebsite(website: WebsiteEntity)

    @Query("SELECT COUNT(*) FROM websites")
    fun getWebsitesCount(): Flow<Int>
}
