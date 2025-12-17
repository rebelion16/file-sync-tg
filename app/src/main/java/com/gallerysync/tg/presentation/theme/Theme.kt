package com.gallerysync.tg.presentation.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.gallerysync.tg.domain.model.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = PurplePrimary,
    onPrimary = DarkTextPrimary,
    primaryContainer = PurplePrimaryDark,
    onPrimaryContainer = DarkTextPrimary,
    secondary = CyanSecondary,
    onSecondary = DarkBackground,
    secondaryContainer = CyanSecondaryDark,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = Success,
    onTertiary = DarkBackground,
    error = Error,
    onError = DarkTextPrimary,
    errorContainer = Error.copy(alpha = 0.2f),
    onErrorContainer = Error,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkTextDisabled,
    outlineVariant = DarkSurface
)

private val LightColorScheme = lightColorScheme(
    primary = PurplePrimaryDark,
    onPrimary = LightCard,
    primaryContainer = PurplePrimary.copy(alpha = 0.1f),
    onPrimaryContainer = PurplePrimaryDark,
    secondary = CyanSecondaryDark,
    onSecondary = LightCard,
    secondaryContainer = CyanSecondary.copy(alpha = 0.1f),
    onSecondaryContainer = CyanSecondaryDark,
    tertiary = Success,
    onTertiary = LightCard,
    error = Error,
    onError = LightCard,
    errorContainer = Error.copy(alpha = 0.1f),
    onErrorContainer = Error,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightCard,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurface,
    onSurfaceVariant = LightTextSecondary,
    outline = LightTextDisabled,
    outlineVariant = LightSurface
)

@Composable
fun GallerySyncTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
