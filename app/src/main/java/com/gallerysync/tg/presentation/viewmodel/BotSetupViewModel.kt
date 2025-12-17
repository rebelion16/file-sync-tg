package com.gallerysync.tg.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gallerysync.tg.data.preferences.UserPreferences
import com.gallerysync.tg.data.repository.TelegramRepository
import com.gallerysync.tg.data.repository.TelegramResult
import com.gallerysync.tg.domain.model.BotConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BotSetupUiState(
    val token: String = "",
    val chatId: String = "",
    val tokenError: String? = null,
    val chatIdError: String? = null,
    val isLoading: Boolean = false,
    val connectionStatus: String? = null,
    val isConnectionSuccessful: Boolean = false,
    val botUsername: String? = null,
    val isConfigured: Boolean = false
)

@HiltViewModel
class BotSetupViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val telegramRepository: TelegramRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(BotSetupUiState())
    val uiState: StateFlow<BotSetupUiState> = _uiState.asStateFlow()
    
    init {
        loadExistingConfig()
    }
    
    private fun loadExistingConfig() {
        viewModelScope.launch {
            val config = userPreferences.botConfig.first()
            _uiState.value = _uiState.value.copy(
                token = config.token,
                chatId = config.chatId,
                botUsername = config.botUsername,
                isConnectionSuccessful = config.isValid
            )
        }
    }
    
    fun updateToken(token: String) {
        _uiState.value = _uiState.value.copy(
            token = token,
            tokenError = null,
            connectionStatus = null,
            isConnectionSuccessful = false
        )
    }
    
    fun updateChatId(chatId: String) {
        _uiState.value = _uiState.value.copy(
            chatId = chatId,
            chatIdError = null
        )
    }
    
    fun testConnection() {
        val token = _uiState.value.token.trim()
        if (token.isBlank()) {
            _uiState.value = _uiState.value.copy(tokenError = "Token tidak boleh kosong")
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, connectionStatus = null)
            
            when (val result = telegramRepository.validateBotToken(token)) {
                is TelegramResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        connectionStatus = "✓ Koneksi berhasil! Bot: @${result.data.botUsername}",
                        isConnectionSuccessful = true,
                        botUsername = result.data.botUsername
                    )
                }
                is TelegramResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        connectionStatus = "✗ ${result.message}",
                        isConnectionSuccessful = false
                    )
                }
            }
        }
    }
    
    fun saveConfig() {
        val chatId = _uiState.value.chatId.trim()
        if (chatId.isBlank()) {
            _uiState.value = _uiState.value.copy(chatIdError = "Chat ID tidak boleh kosong")
            return
        }
        
        viewModelScope.launch {
            val config = BotConfig(
                token = _uiState.value.token.trim(),
                chatId = chatId,
                botUsername = _uiState.value.botUsername,
                isValid = true
            )
            userPreferences.saveBotConfig(config)
            _uiState.value = _uiState.value.copy(isConfigured = true)
        }
    }
}
