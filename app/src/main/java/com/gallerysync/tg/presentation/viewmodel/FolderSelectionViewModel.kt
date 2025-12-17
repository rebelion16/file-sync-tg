package com.gallerysync.tg.presentation.viewmodel

import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gallerysync.tg.data.repository.FolderRepository
import com.gallerysync.tg.domain.model.WatchedFolder
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class FolderSelectionViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val folderRepository: FolderRepository
) : ViewModel() {
    
    private val _folders = MutableStateFlow<List<WatchedFolder>>(emptyList())
    val folders: StateFlow<List<WatchedFolder>> = _folders.asStateFlow()
    
    private val _selectedCount = MutableStateFlow(0)
    val selectedCount: StateFlow<Int> = _selectedCount.asStateFlow()
    
    init {
        loadFolders()
    }
    
    private fun loadFolders() {
        viewModelScope.launch {
            val mediaFolders = getMediaFolders()
            _folders.value = mediaFolders
            updateSelectedCount()
        }
    }
    
    private fun getMediaFolders(): List<WatchedFolder> {
        val folders = mutableMapOf<String, Int>()
        
        // Query images
        val imageProjection = arrayOf(MediaStore.Images.Media.DATA)
        context.contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            imageProjection,
            null,
            null,
            null
        )?.use { cursor ->
            val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            while (cursor.moveToNext()) {
                val path = cursor.getString(dataColumn)
                val folder = File(path).parent ?: continue
                folders[folder] = (folders[folder] ?: 0) + 1
            }
        }
        
        // Query videos
        val videoProjection = arrayOf(MediaStore.Video.Media.DATA)
        context.contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            videoProjection,
            null,
            null,
            null
        )?.use { cursor ->
            val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
            while (cursor.moveToNext()) {
                val path = cursor.getString(dataColumn)
                val folder = File(path).parent ?: continue
                folders[folder] = (folders[folder] ?: 0) + 1
            }
        }
        
        // Define common folders to auto-select
        val cameraPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM).absolutePath + "/Camera"
        
        return folders.map { (path, count) ->
            WatchedFolder(
                path = path,
                name = File(path).name,
                isEnabled = path == cameraPath,
                itemCount = count
            )
        }.sortedByDescending { it.itemCount }
    }
    
    fun toggleFolder(folder: WatchedFolder) {
        _folders.value = _folders.value.map {
            if (it.path == folder.path) it.copy(isEnabled = !it.isEnabled) else it
        }
        updateSelectedCount()
    }
    
    private fun updateSelectedCount() {
        _selectedCount.value = _folders.value.count { it.isEnabled }
    }
    
    fun saveFolders() {
        viewModelScope.launch {
            val selectedFolders = _folders.value.filter { it.isEnabled }
            folderRepository.insertAllFolders(selectedFolders)
        }
    }
}
