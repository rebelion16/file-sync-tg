package com.gallerysync.tg.domain.model

data class SyncedMedia(
    val id: String,
    val localPath: String,
    val fileName: String,
    val fileSize: Long,
    val mediaType: MediaType,
    val syncStatus: SyncStatus,
    val telegramMessageId: Long? = null,
    val syncedAt: Long? = null,
    val errorMessage: String? = null,
    val retryCount: Int = 0
)

enum class SyncStatus {
    PENDING,
    UPLOADING,
    SUCCESS,
    FAILED
}
