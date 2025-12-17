package com.gallerysync.tg.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gallerysync.tg.domain.model.ThemeMode
import com.gallerysync.tg.presentation.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onNavigateToBotSetup: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengaturan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Telegram Bot Section
            SettingsSection(title = "🤖 Telegram Bot") {
                SettingsItem(
                    title = "Bot Token",
                    subtitle = uiState.botToken.take(20) + "...",
                    onClick = onNavigateToBotSetup
                )
                SettingsItem(
                    title = "Chat Tujuan",
                    subtitle = uiState.chatId,
                    onClick = onNavigateToBotSetup
                )
                SettingsItem(
                    title = "Test Koneksi",
                    subtitle = if (uiState.isConnected) "Terhubung" else "Terputus",
                    onClick = { viewModel.testConnection() }
                )
            }
            
            HorizontalDivider()
            
            // Appearance Section
            SettingsSection(title = "🎨 Tampilan") {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "Tema",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = uiState.themeMode == mode,
                                onClick = { viewModel.setTheme(mode) },
                                label = {
                                    Text(
                                        when (mode) {
                                            ThemeMode.SYSTEM -> "Sistem"
                                            ThemeMode.LIGHT -> "Terang"
                                            ThemeMode.DARK -> "Gelap"
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }
            
            HorizontalDivider()
            
            // Notifications Section
            SettingsSection(title = "🔔 Notifikasi") {
                SettingsToggle(
                    title = "Notif Upload Selesai",
                    isChecked = uiState.notifyOnComplete,
                    onToggle = { viewModel.setNotifyOnComplete(it) }
                )
                SettingsToggle(
                    title = "Notif Upload Gagal",
                    isChecked = uiState.notifyOnFail,
                    onToggle = { viewModel.setNotifyOnFail(it) }
                )
                SettingsToggle(
                    title = "Silent Mode",
                    isChecked = uiState.silentMode,
                    onToggle = { viewModel.setSilentMode(it) }
                )
            }
            
            HorizontalDivider()
            
            // Data Section
            SettingsSection(title = "💾 Data") {
                SettingsItem(
                    title = "Hapus Cache",
                    subtitle = "Membersihkan data temporary",
                    onClick = { viewModel.clearCache() }
                )
                SettingsItem(
                    title = "Reset Aplikasi",
                    subtitle = "Menghapus semua data",
                    onClick = { viewModel.resetApp() }
                )
            }
            
            HorizontalDivider()
            
            // About Section
            SettingsSection(title = "ℹ️ Tentang") {
                SettingsItem(
                    title = "Versi",
                    subtitle = "1.0.0",
                    onClick = {}
                )
                SettingsItem(
                    title = "Kebijakan Privasi",
                    subtitle = "",
                    onClick = {}
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        content()
    }
}

@Composable
private fun SettingsItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsToggle(
    title: String,
    isChecked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = isChecked,
            onCheckedChange = onToggle
        )
    }
}
