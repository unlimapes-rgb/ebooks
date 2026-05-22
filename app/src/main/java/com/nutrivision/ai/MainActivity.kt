package com.nutrivision.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.nutrivision.ai.core.navigation.NutriVisionNavGraph
import com.nutrivision.ai.core.theme.NutriVisionTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single-activity host. All screens are Compose destinations declared in
 * [NutriVisionNavGraph]. We use the AndroidX SplashScreen API for a native
 * splash with a smooth handoff to Compose.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            NutriVisionTheme {
                NutriVisionNavGraph()
            }
        }
    }
}
