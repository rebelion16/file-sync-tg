package com.gallerysync.tg.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gallerysync.tg.domain.model.MediaType
import com.gallerysync.tg.domain.model.SyncStatus

@Entity(tableName = "synced_media")
data class SyncedMediaEntity(
    @PrimaryKey val id: String,
    val localPath: String,
    val fileName: String,
    val fileSize: Long,
    val mediaType: String,
    val syncStatus: String,
    val telegramMessageId: Long? = null,
    val syncedAt: Long? = null,
    val errorMessage: String? = null,
    val retryCount: Int = 0
) {
    fun toSyncedMedia() = com.gallerysync.tg.domain.model.SyncedMedia(
        id = id,
        localPath = localPath,
        fileName = fileName,
        fileSize = fileSize,
        mediaType = MediaType.valueOf(mediaType),
        syncStatus = SyncStatus.valueOf(syncStatus),
        telegramMessageId = telegramMessageId,
        syncedAt = syncedAt,
        errorMessage = errorMessage,
        retryCount = retryCount
    )
    
    companion object {
        fun fromSyncedMedia(syncedMedia: com.gallerysync.tg.domain.model.SyncedMedia) = SyncedMediaEntity(
            id = syncedMedia.id,
            localPath = syncedMedia.localPath,
            fileName = syncedMedia.fileName,
            fileSize = syncedMedia.fileSize,
            mediaType = syncedMedia.mediaType.name,
            syncStatus = syncedMedia.syncStatus.name,
            telegramMessageId = syncedMedia.telegramMessageId,
            syncedAt = syncedMedia.syncedAt,
            errorMessage = syncedMedia.errorMessage,
            retryCount = syncedMedia.retryCount
        )
    }
}
