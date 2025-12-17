package com.gallerysync.tg.domain.model

data class BotConfig(
    val token: String,
    val chatId: String,
    val botUsername: String? = null,
    val isValid: Boolean = false
)
