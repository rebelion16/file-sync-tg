package com.gallerysync.tg.domain.model

data class WatchedFolder(
    val path: String,
    val name: String,
    val isEnabled: Boolean = true,
    val itemCount: Int = 0,
    val lastScanTime: Long = 0
)
