package com.nutrivision.ai.domain.model

/**
 * A single recognised food item with nutritional estimates.
 *
 * @param confidence Detector confidence in [0f, 1f].
 * @param boundingBox Optional normalized bounding box (x, y, w, h in [0f, 1f]) for the
 *   live overlay. Null when the source is a still image classifier.
 */
data class FoodItem(
    val name: String,
    val confidence: Float,
    val portionGrams: Int,
    val nutrition: Nutrition,
    val boundingBox: BoundingBox? = null
) {
    val caloriesPerPortion: Int get() = nutrition.calories
}

data class BoundingBox(val x: Float, val y: Float, val width: Float, val height: Float)
