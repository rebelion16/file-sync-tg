package com.gallerysync.tg.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gallerysync.tg.data.preferences.UserPreferences
import com.gallerysync.tg.data.repository.SyncRepository
import com.gallerysync.tg.domain.model.SyncStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ActivityItem(
    val fileName: String,
    val isSuccess: Boolean,
    val timeAgo: String
)

data class DashboardUiState(
    val isConnected: Boolean = false,
    val botUsername: String? = null,
    val totalSynced: Int = 0,
    val pending: Int = 0,
    val failed: Int = 0,
    val totalSize: Long = 0L,
    val recentActivity: List<ActivityItem> = emptyList()
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val syncRepository: SyncRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    
    init {
        loadDashboardData()
    }
    
    private fun loadDashboardData() {
        viewModelScope.launch {
            // Bot config
            userPreferences.botConfig.collect { config ->
                _uiState.value = _uiState.value.copy(
                    isConnected = config.isValid,
                    botUsername = config.botUsername
                )
            }
        }
        
        viewModelScope.launch {
            syncRepository.getSuccessCount().collect { count ->
                _uiState.value = _uiState.value.copy(totalSynced = count)
            }
        }
        
        viewModelScope.launch {
            syncRepository.getPendingCount().collect { count ->
                _uiState.value = _uiState.value.copy(pending = count)
            }
        }
        
        viewModelScope.launch {
            syncRepository.getFailedCount().collect { count ->
                _uiState.value = _uiState.value.copy(failed = count)
            }
        }
        
        viewModelScope.launch {
            syncRepository.getTotalUploadedSize().collect { size ->
                _uiState.value = _uiState.value.copy(totalSize = size)
            }
        }
        
        viewModelScope.launch {
            syncRepository.getAllSyncedMedia().collect { mediaList ->
                val activities = mediaList.take(10).map { media ->
                    ActivityItem(
                        fileName = media.fileName,
                        isSuccess = media.syncStatus == SyncStatus.SUCCESS,
                        timeAgo = formatTimeAgo(media.syncedAt ?: 0)
                    )
                }
                _uiState.value = _uiState.value.copy(recentActivity = activities)
            }
        }
    }
    
    private fun formatTimeAgo(timestamp: Long): String {
        if (timestamp == 0L) return "Pending"
        val diff = System.currentTimeMillis() - timestamp
        return when {
            diff < 60_000 -> "Just now"
            diff < 3600_000 -> "${diff / 60_000}m ago"
            diff < 86400_000 -> "${diff / 3600_000}h ago"
            else -> "${diff / 86400_000}d ago"
        }
    }
}
