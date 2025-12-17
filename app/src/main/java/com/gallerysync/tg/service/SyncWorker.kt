package com.gallerysync.tg.service

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.gallerysync.tg.data.preferences.UserPreferences
import com.gallerysync.tg.data.repository.SyncRepository
import com.gallerysync.tg.data.repository.TelegramRepository
import com.gallerysync.tg.data.repository.TelegramResult
import com.gallerysync.tg.domain.model.MediaType
import com.gallerysync.tg.domain.model.SyncStatus
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.io.File

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val userPreferences: UserPreferences,
    private val syncRepository: SyncRepository,
    private val telegramRepository: TelegramRepository
) : CoroutineWorker(context, workerParams) {
    
    override suspend fun doWork(): Result {
        val botConfig = userPreferences.botConfig.first()
        if (!botConfig.isValid) {
            return Result.failure()
        }
        
        val pendingMedia = syncRepository.getPendingMedia()
        if (pendingMedia.isEmpty()) {
            return Result.success()
        }
        
        var successCount = 0
        var failCount = 0
        
        for (media in pendingMedia) {
            val file = File(media.localPath)
            if (!file.exists()) {
                syncRepository.updateMedia(
                    media.copy(
                        syncStatus = SyncStatus.FAILED,
                        errorMessage = "File not found"
                    )
                )
                failCount++
                continue
            }
            
            // Update status to uploading
            syncRepository.updateMedia(media.copy(syncStatus = SyncStatus.UPLOADING))
            
            val result = when (media.mediaType) {
                MediaType.PHOTO -> telegramRepository.sendPhoto(
                    token = botConfig.token,
                    chatId = botConfig.chatId,
                    file = file,
                    caption = media.fileName
                )
                MediaType.VIDEO -> telegramRepository.sendVideo(
                    token = botConfig.token,
                    chatId = botConfig.chatId,
                    file = file,
                    caption = media.fileName
                )
            }
            
            when (result) {
                is TelegramResult.Success -> {
                    syncRepository.updateMedia(
                        media.copy(
                            syncStatus = SyncStatus.SUCCESS,
                            telegramMessageId = result.data,
                            syncedAt = System.currentTimeMillis()
                        )
                    )
                    successCount++
                }
                is TelegramResult.Error -> {
                    syncRepository.updateMedia(
                        media.copy(
                            syncStatus = SyncStatus.FAILED,
                            errorMessage = result.message,
                            retryCount = media.retryCount + 1
                        )
                    )
                    failCount++
                }
            }
        }
        
        return if (failCount == 0) Result.success() else Result.retry()
    }
}
