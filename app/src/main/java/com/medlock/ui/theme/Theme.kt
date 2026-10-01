package com.medlock.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = MedlockTeal,
    onPrimary = MedlockWhite,
    primaryContainer = MedlockTeal,
    onPrimaryContainer = MedlockWhite,
    secondary = MedlockSlateGray,
    onSecondary = MedlockWhite,
    background = MedlockWarmWhite,
    onBackground = MedlockNavy,
    surface = MedlockWhite,
    onSurface = MedlockNavy,
    error = MedlockAmberWarning,
    onError = MedlockNavy
)

/**
 * MEDLOCK Material 3 Theme with system bar icon contrast management.
 * Follows Google Android Skills 'system/edge-to-edge' and 'theming/styles'.
 */
@Composable
fun MedlockTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            // Enforce dark icons on light warm-white background for elderly readability
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = MedlockTypography,
        content = content
    )
}
