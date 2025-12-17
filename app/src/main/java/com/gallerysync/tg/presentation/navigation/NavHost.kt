package com.gallerysync.tg.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gallerysync.tg.presentation.ui.screens.*
import com.gallerysync.tg.presentation.viewmodel.MainViewModel

@Composable
fun GallerySyncNavHost(
    navController: NavHostController = rememberNavController()
) {
    val mainViewModel: MainViewModel = hiltViewModel()
    val isOnboardingCompleted by mainViewModel.isOnboardingCompleted.collectAsState()
    val isBotConfigured by mainViewModel.isBotConfigured.collectAsState()
    
    val startDestination = when {
        !isOnboardingCompleted -> Screen.Onboarding.route
        !isBotConfigured -> Screen.BotSetup.route
        else -> Screen.Dashboard.route
    }
    
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateNext = {
                    navController.navigate(startDestination) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onComplete = {
                    mainViewModel.completeOnboarding()
                    navController.navigate(Screen.BotSetup.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.BotSetup.route) {
            BotSetupScreen(
                onContinue = {
                    navController.navigate(Screen.Permissions.route)
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Permissions.route) {
            PermissionsScreen(
                onPermissionsGranted = {
                    navController.navigate(Screen.FolderSelection.route)
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.FolderSelection.route) {
            FolderSelectionScreen(
                onComplete = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.BotSetup.route) { inclusive = true }
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToGallery = {
                    navController.navigate(Screen.Gallery.route)
                },
                onNavigateToHistory = {
                    navController.navigate(Screen.History.route)
                },
                onNavigateToAutoSync = {
                    navController.navigate(Screen.AutoSyncSettings.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToFolders = {
                    navController.navigate(Screen.FolderSelection.route)
                }
            )
        }
        
        composable(Screen.Gallery.route) {
            GalleryScreen(
                onUpload = {
                    navController.navigate(Screen.UploadProgress.route)
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.UploadProgress.route) {
            UploadProgressScreen(
                onComplete = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.History.route) {
            HistoryScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.AutoSyncSettings.route) {
            AutoSyncSettingsScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(
                onBack = {
                    navController.popBackStack()
                },
                onNavigateToBotSetup = {
                    navController.navigate(Screen.BotSetup.route)
                }
            )
        }
    }
}
