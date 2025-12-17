package com.gallerysync.tg.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gallerysync.tg.presentation.viewmodel.BotSetupViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BotSetupScreen(
    onContinue: () -> Unit,
    onBack: () -> Unit,
    viewModel: BotSetupViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(uiState.isConfigured) {
        if (uiState.isConfigured) {
            onContinue()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Konfigurasi Bot") },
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
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon
            Text(
                text = "🤖",
                fontSize = 64.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Setup Bot Token",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Bot Token Input
            var showToken by remember { mutableStateOf(false) }
            
            OutlinedTextField(
                value = uiState.token,
                onValueChange = { viewModel.updateToken(it) },
                label = { Text("Bot Token") },
                placeholder = { Text("123456:ABC-DEFxxx…") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showToken = !showToken }) {
                        Icon(
                            if (showToken) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            "Toggle visibility"
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isError = uiState.tokenError != null
            )
            
            if (uiState.tokenError != null) {
                Text(
                    text = uiState.tokenError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 4.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Chat ID Input
            OutlinedTextField(
                value = uiState.chatId,
                onValueChange = { viewModel.updateChatId(it) },
                label = { Text("Chat ID / Username") },
                placeholder = { Text("@username atau -123456789") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = uiState.chatIdError != null
            )
            
            if (uiState.chatIdError != null) {
                Text(
                    text = uiState.chatIdError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 4.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Tutorial section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "ℹ️ Cara mendapatkan:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("1. Chat @BotFather di Telegram", style = MaterialTheme.typography.bodyMedium)
                    Text("2. Kirim /newbot", style = MaterialTheme.typography.bodyMedium)
                    Text("3. Copy token yang diberikan", style = MaterialTheme.typography.bodyMedium)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Test Connection Button
            OutlinedButton(
                onClick = { viewModel.testConnection() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading && uiState.token.isNotBlank()
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("✓ Test Koneksi")
            }
            
            if (uiState.connectionStatus != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.connectionStatus!!,
                    color = if (uiState.isConnectionSuccessful) 
                        MaterialTheme.colorScheme.primary 
                    else 
                        MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Continue Button
            Button(
                onClick = { viewModel.saveConfig() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = uiState.isConnectionSuccessful && uiState.chatId.isNotBlank()
            ) {
                Text("Lanjutkan →")
            }
        }
    }
}
