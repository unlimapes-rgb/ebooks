package com.nutrivision.ai.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.nutrivision.ai.core.theme.BrandColors

/** Animated horizontal scan line that sweeps top-to-bottom for the camera viewfinder. */
@Composable
fun ScanLineOverlay(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "scan")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanProgress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val y = size.height * progress
        val gradient = Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                BrandColors.NeonGreen.copy(alpha = 0.35f),
                BrandColors.NeonGreen,
                BrandColors.NeonGreen.copy(alpha = 0.35f),
                Color.Transparent
            ),
            startY = y - 60f,
            endY = y + 60f
        )
        drawRect(
            brush = gradient,
            topLeft = Offset(0f, y - 60f),
            size = Size(size.width, 120f)
        )
    }
}
