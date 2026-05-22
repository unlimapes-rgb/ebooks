package com.nutrivision.ai.core.navigation

/**
 * Strongly-typed route IDs. Centralizing them avoids string typos and makes
 * deep-link wiring straightforward later.
 */
object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val SCANNER = "scanner"
    const val RESULTS = "results"
    const val RECIPES = "recipes"
    const val HISTORY = "history"
    const val PROFILE = "profile"
    const val CHAT = "chat"

    /** Top-level destinations shown in the bottom navigation bar. */
    val topLevel = setOf(HOME, HISTORY, RECIPES, CHAT, PROFILE)
}
