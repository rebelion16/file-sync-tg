package com.gallerysync.tg.presentation.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object BotSetup : Screen("bot_setup")
    object Permissions : Screen("permissions")
    object FolderSelection : Screen("folder_selection")
    object Dashboard : Screen("dashboard")
    object Gallery : Screen("gallery")
    object UploadProgress : Screen("upload_progress")
    object History : Screen("history")
    object AutoSyncSettings : Screen("auto_sync_settings")
    object Settings : Screen("settings")
}
