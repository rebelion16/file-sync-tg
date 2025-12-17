package com.gallerysync.tg.data.local.dao

import androidx.room.*
import com.gallerysync.tg.data.local.entity.WatchedFolderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchedFolderDao {
    
    @Query("SELECT * FROM watched_folders ORDER BY name ASC")
    fun getAllFolders(): Flow<List<WatchedFolderEntity>>
    
    @Query("SELECT * FROM watched_folders WHERE isEnabled = 1")
    fun getEnabledFolders(): Flow<List<WatchedFolderEntity>>
    
    @Query("SELECT * FROM watched_folders WHERE isEnabled = 1")
    suspend fun getEnabledFoldersSync(): List<WatchedFolderEntity>
    
    @Query("SELECT * FROM watched_folders WHERE path = :path")
    suspend fun getFolderByPath(path: String): WatchedFolderEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(folder: WatchedFolderEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(folders: List<WatchedFolderEntity>)
    
    @Update
    suspend fun update(folder: WatchedFolderEntity)
    
    @Delete
    suspend fun delete(folder: WatchedFolderEntity)
    
    @Query("DELETE FROM watched_folders")
    suspend fun deleteAll()
}
