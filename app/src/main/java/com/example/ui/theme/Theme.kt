package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val PuroWhiteColorScheme = lightColorScheme(
    primary = ObsidianBlack,
    onPrimary = PureWhite,
    primaryContainer = PureWhite,
    onPrimaryContainer = ObsidianBlack,
    secondary = MatteCharcoal,
    onSecondary = PureWhite,
    secondaryContainer = PureWhite,
    onSecondaryContainer = ObsidianBlack,
    tertiary = SecondaryInk,
    onTertiary = PureWhite,
    background = PureWhite,
    onBackground = ObsidianBlack,
    surface = PureWhite,
    onSurface = ObsidianBlack,
    surfaceVariant = PureWhite,
    onSurfaceVariant = SecondaryInk,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = PureWhite,
    surfaceContainer = PureWhite,
    surfaceContainerHigh = PureWhite,
    surfaceContainerHighest = PureWhite,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder,
    error = ObsidianBlack,
    onError = PureWhite
)

@Composable
fun PuroLauncherTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = true
                insetsController.isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = PuroWhiteColorScheme,
        typography = PuroTypography,
        content = content
    )
}
