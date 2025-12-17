package com.gallerysync.tg.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gallerysync.tg.domain.model.WatchedFolder

@Entity(tableName = "watched_folders")
data class WatchedFolderEntity(
    @PrimaryKey val path: String,
    val name: String,
    val isEnabled: Boolean = true,
    val itemCount: Int = 0,
    val lastScanTime: Long = 0
) {
    fun toWatchedFolder() = WatchedFolder(
        path = path,
        name = name,
        isEnabled = isEnabled,
        itemCount = itemCount,
        lastScanTime = lastScanTime
    )
    
    companion object {
        fun fromWatchedFolder(folder: WatchedFolder) = WatchedFolderEntity(
            path = folder.path,
            name = folder.name,
            isEnabled = folder.isEnabled,
            itemCount = folder.itemCount,
            lastScanTime = folder.lastScanTime
        )
    }
}
