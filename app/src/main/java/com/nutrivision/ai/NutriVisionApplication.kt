package com.nutrivision.ai

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point. The @HiltAndroidApp annotation triggers Hilt's
 * code generation, including a base class that serves as the application-level
 * dependency container.
 */
@HiltAndroidApp
class NutriVisionApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Place app-wide initialization here (Timber, Firebase, crash reporting…).
    }
}
