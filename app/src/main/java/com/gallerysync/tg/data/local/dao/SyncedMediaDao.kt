package com.gallerysync.tg.data.local.dao

import androidx.room.*
import com.gallerysync.tg.data.local.entity.SyncedMediaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncedMediaDao {
    
    @Query("SELECT * FROM synced_media ORDER BY syncedAt DESC")
    fun getAllSyncedMedia(): Flow<List<SyncedMediaEntity>>
    
    @Query("SELECT * FROM synced_media WHERE syncStatus = :status ORDER BY syncedAt DESC")
    fun getMediaByStatus(status: String): Flow<List<SyncedMediaEntity>>
    
    @Query("SELECT * FROM synced_media WHERE syncStatus = 'PENDING' OR syncStatus = 'FAILED' ORDER BY retryCount ASC")
    suspend fun getPendingMedia(): List<SyncedMediaEntity>
    
    @Query("SELECT * FROM synced_media WHERE id = :id")
    suspend fun getMediaById(id: String): SyncedMediaEntity?
    
    @Query("SELECT * FROM synced_media WHERE localPath = :path")
    suspend fun getMediaByPath(path: String): SyncedMediaEntity?
    
    @Query("SELECT COUNT(*) FROM synced_media WHERE syncStatus = 'SUCCESS'")
    fun getSuccessCount(): Flow<Int>
    
    @Query("SELECT COUNT(*) FROM synced_media WHERE syncStatus = 'PENDING'")
    fun getPendingCount(): Flow<Int>
    
    @Query("SELECT COUNT(*) FROM synced_media WHERE syncStatus = 'FAILED'")
    fun getFailedCount(): Flow<Int>
    
    @Query("SELECT SUM(fileSize) FROM synced_media WHERE syncStatus = 'SUCCESS'")
    fun getTotalUploadedSize(): Flow<Long?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(media: SyncedMediaEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(mediaList: List<SyncedMediaEntity>)
    
    @Update
    suspend fun update(media: SyncedMediaEntity)
    
    @Delete
    suspend fun delete(media: SyncedMediaEntity)
    
    @Query("DELETE FROM synced_media WHERE syncStatus = 'SUCCESS'")
    suspend fun deleteSuccessful()
    
    @Query("DELETE FROM synced_media")
    suspend fun deleteAll()
}
