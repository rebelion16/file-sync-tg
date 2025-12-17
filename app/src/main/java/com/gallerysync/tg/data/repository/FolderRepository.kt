package com.gallerysync.tg.data.repository

import com.gallerysync.tg.data.local.dao.WatchedFolderDao
import com.gallerysync.tg.data.local.entity.WatchedFolderEntity
import com.gallerysync.tg.domain.model.WatchedFolder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FolderRepository @Inject constructor(
    private val watchedFolderDao: WatchedFolderDao
) {
    fun getAllFolders(): Flow<List<WatchedFolder>> =
        watchedFolderDao.getAllFolders().map { list ->
            list.map { it.toWatchedFolder() }
        }
    
    fun getEnabledFolders(): Flow<List<WatchedFolder>> =
        watchedFolderDao.getEnabledFolders().map { list ->
            list.map { it.toWatchedFolder() }
        }
    
    suspend fun getEnabledFoldersSync(): List<WatchedFolder> =
        watchedFolderDao.getEnabledFoldersSync().map { it.toWatchedFolder() }
    
    suspend fun getFolderByPath(path: String): WatchedFolder? =
        watchedFolderDao.getFolderByPath(path)?.toWatchedFolder()
    
    suspend fun insertFolder(folder: WatchedFolder) {
        watchedFolderDao.insert(WatchedFolderEntity.fromWatchedFolder(folder))
    }
    
    suspend fun insertAllFolders(folders: List<WatchedFolder>) {
        watchedFolderDao.insertAll(folders.map { WatchedFolderEntity.fromWatchedFolder(it) })
    }
    
    suspend fun updateFolder(folder: WatchedFolder) {
        watchedFolderDao.update(WatchedFolderEntity.fromWatchedFolder(folder))
    }
    
    suspend fun deleteFolder(folder: WatchedFolder) {
        watchedFolderDao.delete(WatchedFolderEntity.fromWatchedFolder(folder))
    }
    
    suspend fun deleteAll() {
        watchedFolderDao.deleteAll()
    }
}
