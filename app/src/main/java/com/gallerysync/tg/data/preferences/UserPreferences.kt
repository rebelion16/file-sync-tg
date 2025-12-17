package com.gallerysync.tg.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.gallerysync.tg.domain.model.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore
    
    // Keys
    private object Keys {
        // Onboarding
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        
        // Bot Config
        val BOT_TOKEN = stringPreferencesKey("bot_token")
        val CHAT_ID = stringPreferencesKey("chat_id")
        val BOT_USERNAME = stringPreferencesKey("bot_username")
        val BOT_VALID = booleanPreferencesKey("bot_valid")
        
        // Theme
        val THEME_MODE = stringPreferencesKey("theme_mode")
        
        // Sync Settings
        val AUTO_SYNC_ENABLED = booleanPreferencesKey("auto_sync_enabled")
        val SYNC_MODE = stringPreferencesKey("sync_mode")
        val INTERVAL_MINUTES = intPreferencesKey("interval_minutes")
        val DAILY_HOUR = intPreferencesKey("daily_hour")
        val DAILY_MINUTE = intPreferencesKey("daily_minute")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only")
        val ALLOW_MOBILE_DATA = booleanPreferencesKey("allow_mobile_data")
        val ALLOW_ROAMING = booleanPreferencesKey("allow_roaming")
        val MIN_BATTERY_LEVEL = intPreferencesKey("min_battery_level")
        val UPLOAD_QUALITY = stringPreferencesKey("upload_quality")
        val ADD_CAPTION = booleanPreferencesKey("add_caption")
        val CAPTION_FORMAT = stringPreferencesKey("caption_format")
        val NOTIFY_ON_COMPLETE = booleanPreferencesKey("notify_on_complete")
        val NOTIFY_ON_FAIL = booleanPreferencesKey("notify_on_fail")
        val SILENT_MODE = booleanPreferencesKey("silent_mode")
    }
    
    // Onboarding
    val isOnboardingCompleted: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_COMPLETED] ?: false
    }
    
    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }
    
    // Bot Config
    val botConfig: Flow<BotConfig> = dataStore.data.map { prefs ->
        BotConfig(
            token = prefs[Keys.BOT_TOKEN] ?: "",
            chatId = prefs[Keys.CHAT_ID] ?: "",
            botUsername = prefs[Keys.BOT_USERNAME],
            isValid = prefs[Keys.BOT_VALID] ?: false
        )
    }
    
    suspend fun saveBotConfig(config: BotConfig) {
        dataStore.edit { prefs ->
            prefs[Keys.BOT_TOKEN] = config.token
            prefs[Keys.CHAT_ID] = config.chatId
            prefs[Keys.BOT_USERNAME] = config.botUsername ?: ""
            prefs[Keys.BOT_VALID] = config.isValid
        }
    }
    
    // Theme
    val themeMode: Flow<ThemeMode> = dataStore.data.map { prefs ->
        val themeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        try {
            ThemeMode.valueOf(themeName)
        } catch (e: Exception) {
            ThemeMode.SYSTEM
        }
    }
    
    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }
    
    // Sync Settings
    val syncSettings: Flow<SyncSettings> = dataStore.data.map { prefs ->
        SyncSettings(
            isAutoSyncEnabled = prefs[Keys.AUTO_SYNC_ENABLED] ?: false,
            syncMode = try {
                SyncMode.valueOf(prefs[Keys.SYNC_MODE] ?: SyncMode.INTERVAL.name)
            } catch (e: Exception) {
                SyncMode.INTERVAL
            },
            intervalMinutes = prefs[Keys.INTERVAL_MINUTES] ?: 30,
            dailyHour = prefs[Keys.DAILY_HOUR] ?: 2,
            dailyMinute = prefs[Keys.DAILY_MINUTE] ?: 0,
            wifiOnly = prefs[Keys.WIFI_ONLY] ?: true,
            allowMobileData = prefs[Keys.ALLOW_MOBILE_DATA] ?: false,
            allowRoaming = prefs[Keys.ALLOW_ROAMING] ?: false,
            minBatteryLevel = prefs[Keys.MIN_BATTERY_LEVEL] ?: 20,
            uploadQuality = try {
                UploadQuality.valueOf(prefs[Keys.UPLOAD_QUALITY] ?: UploadQuality.ORIGINAL.name)
            } catch (e: Exception) {
                UploadQuality.ORIGINAL
            },
            addCaption = prefs[Keys.ADD_CAPTION] ?: true,
            captionFormat = prefs[Keys.CAPTION_FORMAT] ?: "{filename} - {date}",
            notifyOnComplete = prefs[Keys.NOTIFY_ON_COMPLETE] ?: true,
            notifyOnFail = prefs[Keys.NOTIFY_ON_FAIL] ?: true,
            silentMode = prefs[Keys.SILENT_MODE] ?: false
        )
    }
    
    suspend fun saveSyncSettings(settings: SyncSettings) {
        dataStore.edit { prefs ->
            prefs[Keys.AUTO_SYNC_ENABLED] = settings.isAutoSyncEnabled
            prefs[Keys.SYNC_MODE] = settings.syncMode.name
            prefs[Keys.INTERVAL_MINUTES] = settings.intervalMinutes
            prefs[Keys.DAILY_HOUR] = settings.dailyHour
            prefs[Keys.DAILY_MINUTE] = settings.dailyMinute
            prefs[Keys.WIFI_ONLY] = settings.wifiOnly
            prefs[Keys.ALLOW_MOBILE_DATA] = settings.allowMobileData
            prefs[Keys.ALLOW_ROAMING] = settings.allowRoaming
            prefs[Keys.MIN_BATTERY_LEVEL] = settings.minBatteryLevel
            prefs[Keys.UPLOAD_QUALITY] = settings.uploadQuality.name
            prefs[Keys.ADD_CAPTION] = settings.addCaption
            prefs[Keys.CAPTION_FORMAT] = settings.captionFormat
            prefs[Keys.NOTIFY_ON_COMPLETE] = settings.notifyOnComplete
            prefs[Keys.NOTIFY_ON_FAIL] = settings.notifyOnFail
            prefs[Keys.SILENT_MODE] = settings.silentMode
        }
    }
    
    suspend fun clearAll() {
        dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
