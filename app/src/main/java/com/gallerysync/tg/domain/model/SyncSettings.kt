package com.gallerysync.tg.domain.model

data class SyncSettings(
    val isAutoSyncEnabled: Boolean = false,
    val syncMode: SyncMode = SyncMode.INTERVAL,
    val intervalMinutes: Int = 30,
    val dailyHour: Int = 2,
    val dailyMinute: Int = 0,
    val wifiOnly: Boolean = true,
    val allowMobileData: Boolean = false,
    val allowRoaming: Boolean = false,
    val minBatteryLevel: Int = 20,
    val uploadQuality: UploadQuality = UploadQuality.ORIGINAL,
    val addCaption: Boolean = true,
    val captionFormat: String = "{filename} - {date}",
    val notifyOnComplete: Boolean = true,
    val notifyOnFail: Boolean = true,
    val silentMode: Boolean = false
)

enum class SyncMode {
    EVERY_NEW_PHOTO,
    INTERVAL,
    DAILY
}

enum class UploadQuality {
    ORIGINAL,
    COMPRESSED
}
