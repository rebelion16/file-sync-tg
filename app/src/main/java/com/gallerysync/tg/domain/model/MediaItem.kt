package com.gallerysync.tg.domain.model

data class MediaItem(
    val id: String,
    val localPath: String,
    val fileName: String,
    val fileSize: Long,
    val mediaType: MediaType,
    val dateAdded: Long,
    val dateTaken: Long? = null,
    val thumbnailPath: String? = null,
    val width: Int = 0,
    val height: Int = 0,
    val duration: Long = 0 // For videos, in milliseconds
)

enum class MediaType {
    PHOTO,
    VIDEO
}
