package com.nutrivision.ai.domain.model

import java.time.LocalDateTime

/**
 * A single saved meal scan. One [MealLog] can contain multiple foods - e.g. a
 * tray with rice, chicken, and broccoli would be one log with three items.
 */
data class MealLog(
    val id: Long = 0,
    val timestamp: LocalDateTime,
    val photoPath: String?,
    val items: List<FoodItem>,
    val notes: String? = null
) {
    val totalNutrition: Nutrition
        get() = items.fold(Nutrition.EMPTY) { acc, item -> acc + item.nutrition }
}
