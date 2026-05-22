package com.nutrivision.ai.core.theme

import androidx.compose.ui.graphics.Color

/**
 * Brand palette. The app uses a futuristic neon-green / teal accent on top
 * of a near-black surface for the dark theme, and soft mint surfaces for light.
 */
object BrandColors {
    val NeonGreen = Color(0xFF00E5A8)
    val NeonTeal = Color(0xFF00B8D4)
    val DeepPurple = Color(0xFF7C4DFF)
    val ErrorRed = Color(0xFFFF5252)

    // Dark theme surfaces
    val DarkBg = Color(0xFF0B0F14)
    val DarkSurface = Color(0xFF12181F)
    val DarkSurfaceVariant = Color(0xFF1A222C)
    val DarkOutline = Color(0xFF2A3540)

    // Light theme surfaces
    val LightBg = Color(0xFFF7FBF9)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceVariant = Color(0xFFEAF3EF)
    val LightOutline = Color(0xFFCFD8D5)

    // Macro chips (used across nutrition cards)
    val MacroProtein = Color(0xFFFF7043)
    val MacroCarbs = Color(0xFFFFCA28)
    val MacroFat = Color(0xFF7E57C2)
}
