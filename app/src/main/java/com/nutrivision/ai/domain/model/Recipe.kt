package com.nutrivision.ai.domain.model

enum class Difficulty { EASY, MEDIUM, HARD }

/**
 * AI-generated recipe. The [steps] list is ordered cooking instructions. The
 * [estimatedNutrition] is per-serving.
 */
data class Recipe(
    val id: String,
    val title: String,
    val description: String,
    val ingredients: List<String>,
    val steps: List<String>,
    val cookTimeMinutes: Int,
    val difficulty: Difficulty,
    val servings: Int,
    val estimatedNutrition: Nutrition
)
