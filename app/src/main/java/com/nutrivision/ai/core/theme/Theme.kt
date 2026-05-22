package com.nutrivision.ai.core.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Material 3 theme. Honors:
 * - System dark / light mode
 * - Android 12+ dynamic colors (when [dynamicColor] is true)
 * - Edge-to-edge with status / nav bars matching the app surface.
 */
@Composable
fun NutriVisionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Off by default so the brand identity stays consistent.
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = BrandColors.NeonGreen,
    onPrimary = BrandColors.DarkBg,
    primaryContainer = BrandColors.NeonGreen.copy(alpha = 0.18f),
    onPrimaryContainer = BrandColors.NeonGreen,
    secondary = BrandColors.NeonTeal,
    onSecondary = BrandColors.DarkBg,
    tertiary = BrandColors.DeepPurple,
    onTertiary = BrandColors.DarkBg,
    background = BrandColors.DarkBg,
    onBackground = androidx.compose.ui.graphics.Color(0xFFE6EDF3),
    surface = BrandColors.DarkSurface,
    onSurface = androidx.compose.ui.graphics.Color(0xFFE6EDF3),
    surfaceVariant = BrandColors.DarkSurfaceVariant,
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFFB6C2CD),
    outline = BrandColors.DarkOutline,
    error = BrandColors.ErrorRed
)

private val LightColorScheme = lightColorScheme(
    primary = BrandColors.NeonGreen,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = BrandColors.NeonGreen.copy(alpha = 0.14f),
    onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFF005238),
    secondary = BrandColors.NeonTeal,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    tertiary = BrandColors.DeepPurple,
    onTertiary = androidx.compose.ui.graphics.Color.White,
    background = BrandColors.LightBg,
    onBackground = androidx.compose.ui.graphics.Color(0xFF0B1410),
    surface = BrandColors.LightSurface,
    onSurface = androidx.compose.ui.graphics.Color(0xFF0B1410),
    surfaceVariant = BrandColors.LightSurfaceVariant,
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF425049),
    outline = BrandColors.LightOutline,
    error = BrandColors.ErrorRed
)
