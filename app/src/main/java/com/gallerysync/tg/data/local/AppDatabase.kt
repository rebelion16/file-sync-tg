package com.gallerysync.tg.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.gallerysync.tg.data.local.dao.SyncedMediaDao
import com.gallerysync.tg.data.local.dao.WatchedFolderDao
import com.gallerysync.tg.data.local.entity.SyncedMediaEntity
import com.gallerysync.tg.data.local.entity.WatchedFolderEntity

@Database(
    entities = [
        SyncedMediaEntity::class,
        WatchedFolderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun syncedMediaDao(): SyncedMediaDao
    abstract fun watchedFolderDao(): WatchedFolderDao
    
    companion object {
        const val DATABASE_NAME = "gallery_sync_db"
    }
}
