package com.gallerysync.tg.data.repository

import com.gallerysync.tg.data.remote.api.TelegramApi
import com.gallerysync.tg.domain.model.BotConfig
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

sealed class TelegramResult<T> {
    data class Success<T>(val data: T) : TelegramResult<T>()
    data class Error<T>(val message: String) : TelegramResult<T>()
}

@Singleton
class TelegramRepository @Inject constructor(
    private val telegramApi: TelegramApi
) {
    suspend fun validateBotToken(token: String): TelegramResult<BotConfig> {
        return try {
            val response = telegramApi.getMe(token)
            if (response.isSuccessful && response.body()?.ok == true) {
                val botInfo = response.body()?.result
                TelegramResult.Success(
                    BotConfig(
                        token = token,
                        chatId = "",
                        botUsername = botInfo?.username,
                        isValid = true
                    )
                )
            } else {
                TelegramResult.Error(response.body()?.description ?: "Invalid bot token")
            }
        } catch (e: Exception) {
            TelegramResult.Error(e.message ?: "Network error")
        }
    }
    
    suspend fun sendPhoto(
        token: String,
        chatId: String,
        file: File,
        caption: String? = null
    ): TelegramResult<Long> {
        return try {
            val chatIdBody = chatId.toRequestBody("text/plain".toMediaTypeOrNull())
            val captionBody = caption?.toRequestBody("text/plain".toMediaTypeOrNull())
            
            val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
            val photoPart = MultipartBody.Part.createFormData("photo", file.name, requestFile)
            
            val response = telegramApi.sendPhoto(token, chatIdBody, photoPart, captionBody)
            if (response.isSuccessful && response.body()?.ok == true) {
                TelegramResult.Success(response.body()?.result?.messageId ?: 0L)
            } else {
                TelegramResult.Error(response.body()?.description ?: "Failed to send photo")
            }
        } catch (e: Exception) {
            TelegramResult.Error(e.message ?: "Network error")
        }
    }
    
    suspend fun sendVideo(
        token: String,
        chatId: String,
        file: File,
        caption: String? = null
    ): TelegramResult<Long> {
        return try {
            val chatIdBody = chatId.toRequestBody("text/plain".toMediaTypeOrNull())
            val captionBody = caption?.toRequestBody("text/plain".toMediaTypeOrNull())
            
            val requestFile = file.asRequestBody("video/*".toMediaTypeOrNull())
            val videoPart = MultipartBody.Part.createFormData("video", file.name, requestFile)
            
            val response = telegramApi.sendVideo(token, chatIdBody, videoPart, captionBody)
            if (response.isSuccessful && response.body()?.ok == true) {
                TelegramResult.Success(response.body()?.result?.messageId ?: 0L)
            } else {
                TelegramResult.Error(response.body()?.description ?: "Failed to send video")
            }
        } catch (e: Exception) {
            TelegramResult.Error(e.message ?: "Network error")
        }
    }
    
    suspend fun sendDocument(
        token: String,
        chatId: String,
        file: File,
        caption: String? = null
    ): TelegramResult<Long> {
        return try {
            val chatIdBody = chatId.toRequestBody("text/plain".toMediaTypeOrNull())
            val captionBody = caption?.toRequestBody("text/plain".toMediaTypeOrNull())
            
            val requestFile = file.asRequestBody("application/octet-stream".toMediaTypeOrNull())
            val documentPart = MultipartBody.Part.createFormData("document", file.name, requestFile)
            
            val response = telegramApi.sendDocument(token, chatIdBody, documentPart, captionBody)
            if (response.isSuccessful && response.body()?.ok == true) {
                TelegramResult.Success(response.body()?.result?.messageId ?: 0L)
            } else {
                TelegramResult.Error(response.body()?.description ?: "Failed to send document")
            }
        } catch (e: Exception) {
            TelegramResult.Error(e.message ?: "Network error")
        }
    }
}
