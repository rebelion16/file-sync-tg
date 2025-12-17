package com.gallerysync.tg.data.repository

import com.gallerysync.tg.data.local.dao.SyncedMediaDao
import com.gallerysync.tg.data.local.entity.SyncedMediaEntity
import com.gallerysync.tg.domain.model.SyncStatus
import com.gallerysync.tg.domain.model.SyncedMedia
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncRepository @Inject constructor(
    private val syncedMediaDao: SyncedMediaDao
) {
    fun getAllSyncedMedia(): Flow<List<SyncedMedia>> =
        syncedMediaDao.getAllSyncedMedia().map { list ->
            list.map { it.toSyncedMedia() }
        }
    
    fun getMediaByStatus(status: SyncStatus): Flow<List<SyncedMedia>> =
        syncedMediaDao.getMediaByStatus(status.name).map { list ->
            list.map { it.toSyncedMedia() }
        }
    
    suspend fun getPendingMedia(): List<SyncedMedia> =
        syncedMediaDao.getPendingMedia().map { it.toSyncedMedia() }
    
    suspend fun getMediaById(id: String): SyncedMedia? =
        syncedMediaDao.getMediaById(id)?.toSyncedMedia()
    
    suspend fun getMediaByPath(path: String): SyncedMedia? =
        syncedMediaDao.getMediaByPath(path)?.toSyncedMedia()
    
    fun getSuccessCount(): Flow<Int> = syncedMediaDao.getSuccessCount()
    
    fun getPendingCount(): Flow<Int> = syncedMediaDao.getPendingCount()
    
    fun getFailedCount(): Flow<Int> = syncedMediaDao.getFailedCount()
    
    fun getTotalUploadedSize(): Flow<Long> = syncedMediaDao.getTotalUploadedSize().map { it ?: 0L }
    
    suspend fun insertMedia(media: SyncedMedia) {
        syncedMediaDao.insert(SyncedMediaEntity.fromSyncedMedia(media))
    }
    
    suspend fun insertAllMedia(mediaList: List<SyncedMedia>) {
        syncedMediaDao.insertAll(mediaList.map { SyncedMediaEntity.fromSyncedMedia(it) })
    }
    
    suspend fun updateMedia(media: SyncedMedia) {
        syncedMediaDao.update(SyncedMediaEntity.fromSyncedMedia(media))
    }
    
    suspend fun deleteMedia(media: SyncedMedia) {
        syncedMediaDao.delete(SyncedMediaEntity.fromSyncedMedia(media))
    }
    
    suspend fun deleteSuccessful() {
        syncedMediaDao.deleteSuccessful()
    }
    
    suspend fun deleteAll() {
        syncedMediaDao.deleteAll()
    }
}
