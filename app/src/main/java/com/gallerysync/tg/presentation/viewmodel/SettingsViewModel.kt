package com.gallerysync.tg.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gallerysync.tg.data.preferences.UserPreferences
import com.gallerysync.tg.data.repository.SyncRepository
import com.gallerysync.tg.data.repository.TelegramRepository
import com.gallerysync.tg.data.repository.TelegramResult
import com.gallerysync.tg.domain.model.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val botToken: String = "",
    val chatId: String = "",
    val isConnected: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val notifyOnComplete: Boolean = true,
    val notifyOnFail: Boolean = true,
    val silentMode: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val syncRepository: SyncRepository,
    private val telegramRepository: TelegramRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    init {
        loadSettings()
    }
    
    private fun loadSettings() {
        viewModelScope.launch {
            userPreferences.botConfig.collect { config ->
                _uiState.value = _uiState.value.copy(
                    botToken = config.token,
                    chatId = config.chatId,
                    isConnected = config.isValid
                )
            }
        }
        
        viewModelScope.launch {
            userPreferences.themeMode.collect { mode ->
                _uiState.value = _uiState.value.copy(themeMode = mode)
            }
        }
        
        viewModelScope.launch {
            userPreferences.syncSettings.collect { settings ->
                _uiState.value = _uiState.value.copy(
                    notifyOnComplete = settings.notifyOnComplete,
                    notifyOnFail = settings.notifyOnFail,
                    silentMode = settings.silentMode
                )
            }
        }
    }
    
    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch {
            userPreferences.setThemeMode(mode)
        }
    }
    
    fun setNotifyOnComplete(enabled: Boolean) {
        viewModelScope.launch {
            val current = userPreferences.syncSettings.first()
            userPreferences.saveSyncSettings(current.copy(notifyOnComplete = enabled))
        }
    }
    
    fun setNotifyOnFail(enabled: Boolean) {
        viewModelScope.launch {
            val current = userPreferences.syncSettings.first()
            userPreferences.saveSyncSettings(current.copy(notifyOnFail = enabled))
        }
    }
    
    fun setSilentMode(enabled: Boolean) {
        viewModelScope.launch {
            val current = userPreferences.syncSettings.first()
            userPreferences.saveSyncSettings(current.copy(silentMode = enabled))
        }
    }
    
    fun testConnection() {
        viewModelScope.launch {
            val token = _uiState.value.botToken
            if (token.isNotBlank()) {
                when (telegramRepository.validateBotToken(token)) {
                    is TelegramResult.Success -> {
                        _uiState.value = _uiState.value.copy(isConnected = true)
                    }
                    is TelegramResult.Error -> {
                        _uiState.value = _uiState.value.copy(isConnected = false)
                    }
                }
            }
        }
    }
    
    fun clearCache() {
        viewModelScope.launch {
            syncRepository.deleteSuccessful()
        }
    }
    
    fun resetApp() {
        viewModelScope.launch {
            userPreferences.clearAll()
            syncRepository.deleteAll()
        }
    }
}
