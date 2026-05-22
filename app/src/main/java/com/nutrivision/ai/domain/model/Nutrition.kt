package com.nutrivision.ai.domain.model

/**
 * Macro and micro nutrition estimates for a portion. All units are
 * "per portion" - never per 100g - so totals can be summed for a meal.
 */
data class Nutrition(
    val calories: Int,
    val proteinGrams: Float,
    val carbsGrams: Float,
    val fatGrams: Float,
    val fiberGrams: Float = 0f,
    val sugarGrams: Float = 0f
) {
    operator fun plus(other: Nutrition) = Nutrition(
        calories = calories + other.calories,
        proteinGrams = proteinGrams + other.proteinGrams,
        carbsGrams = carbsGrams + other.carbsGrams,
        fatGrams = fatGrams + other.fatGrams,
        fiberGrams = fiberGrams + other.fiberGrams,
        sugarGrams = sugarGrams + other.sugarGrams
    )

    companion object {
        val EMPTY = Nutrition(0, 0f, 0f, 0f)
    }
}
