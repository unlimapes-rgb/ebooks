package com.nutrivision.ai.data.ml

import com.nutrivision.ai.domain.model.Nutrition

/**
 * Hand-curated lookup table mapping common food labels to nutrition estimates.
 * Used as a fallback / enrichment layer on top of the TFLite classifier
 * (which only returns labels and confidences, not nutrition).
 *
 * Numbers are rough averages per realistic portion, sourced from public
 * nutrition databases. Replace with a remote API (USDA, Edamam) for accuracy.
 */
object NutritionDatabase {

    private data class Entry(val portionGrams: Int, val nutrition: Nutrition)

    private val table: Map<String, Entry> = mapOf(
        "apple" to Entry(180, Nutrition(95, 0.5f, 25f, 0.3f, fiberGrams = 4f, sugarGrams = 19f)),
        "banana" to Entry(120, Nutrition(105, 1.3f, 27f, 0.4f, fiberGrams = 3f, sugarGrams = 14f)),
        "orange" to Entry(140, Nutrition(62, 1.2f, 15f, 0.2f, fiberGrams = 3f, sugarGrams = 12f)),
        "strawberry" to Entry(150, Nutrition(49, 1f, 12f, 0.5f, fiberGrams = 3f, sugarGrams = 7f)),
        "grapes" to Entry(150, Nutrition(104, 1.1f, 27f, 0.2f, sugarGrams = 23f)),
        "watermelon" to Entry(280, Nutrition(85, 1.7f, 21f, 0.4f, sugarGrams = 17f)),
        "pineapple" to Entry(165, Nutrition(82, 0.9f, 22f, 0.2f, sugarGrams = 16f)),
        "mango" to Entry(165, Nutrition(99, 1.4f, 25f, 0.6f, sugarGrams = 23f)),
        "broccoli" to Entry(150, Nutrition(50, 4.2f, 10f, 0.6f, fiberGrams = 4f)),
        "carrot" to Entry(120, Nutrition(50, 1.1f, 12f, 0.3f, fiberGrams = 3.5f)),
        "tomato" to Entry(125, Nutrition(22, 1.1f, 4.8f, 0.2f)),
        "onion" to Entry(110, Nutrition(44, 1.2f, 10f, 0.1f)),
        "garlic" to Entry(10, Nutrition(15, 0.6f, 3.3f, 0.05f)),
        "potato" to Entry(170, Nutrition(161, 4.3f, 37f, 0.2f, fiberGrams = 4f)),
        "cucumber" to Entry(100, Nutrition(16, 0.7f, 3.6f, 0.1f)),
        "lettuce" to Entry(100, Nutrition(15, 1.4f, 2.9f, 0.2f)),
        "spinach" to Entry(100, Nutrition(23, 2.9f, 3.6f, 0.4f, fiberGrams = 2.2f)),
        "egg" to Entry(50, Nutrition(78, 6.3f, 0.6f, 5.3f)),
        "cheese" to Entry(30, Nutrition(115, 7f, 0.4f, 9.3f)),
        "milk" to Entry(240, Nutrition(149, 8f, 12f, 8f, sugarGrams = 12f)),
        "yogurt" to Entry(170, Nutrition(100, 17f, 6f, 0.7f)),
        "butter" to Entry(14, Nutrition(102, 0.1f, 0f, 11.5f)),
        "bread" to Entry(40, Nutrition(80, 4f, 14f, 1f, fiberGrams = 1.2f)),
        "toast" to Entry(40, Nutrition(80, 4f, 14f, 1f)),
        "bagel" to Entry(105, Nutrition(277, 11f, 55f, 1.7f)),
        "croissant" to Entry(60, Nutrition(272, 5.5f, 31f, 14f)),
        "sandwich" to Entry(220, Nutrition(360, 20f, 35f, 14f)),
        "burger" to Entry(240, Nutrition(540, 25f, 40f, 30f)),
        "pizza" to Entry(110, Nutrition(285, 12f, 36f, 10f)),
        "hot dog" to Entry(98, Nutrition(290, 11f, 24f, 17f)),
        "fries" to Entry(115, Nutrition(365, 4f, 48f, 17f)),
        "nachos" to Entry(170, Nutrition(346, 9f, 36f, 19f)),
        "taco" to Entry(170, Nutrition(226, 9f, 20f, 13f)),
        "burrito" to Entry(330, Nutrition(540, 23f, 67f, 21f)),
        "sushi" to Entry(220, Nutrition(350, 9f, 65f, 7f)),
        "ramen" to Entry(450, Nutrition(436, 18f, 56f, 16f)),
        "noodles" to Entry(180, Nutrition(220, 8f, 43f, 1.5f)),
        "pasta" to Entry(220, Nutrition(288, 11f, 56f, 1.5f)),
        "spaghetti" to Entry(220, Nutrition(288, 11f, 56f, 1.5f)),
        "salad" to Entry(200, Nutrition(120, 4f, 14f, 6f)),
        "soup" to Entry(245, Nutrition(150, 7f, 18f, 5f)),
        "rice" to Entry(160, Nutrition(206, 4.3f, 45f, 0.4f)),
        "fried rice" to Entry(200, Nutrition(333, 12f, 41f, 12f)),
        "chicken" to Entry(140, Nutrition(231, 43f, 0f, 5f)),
        "steak" to Entry(220, Nutrition(614, 58f, 0f, 41f)),
        "bacon" to Entry(28, Nutrition(120, 9f, 0.3f, 9f)),
        "salmon" to Entry(150, Nutrition(280, 39f, 0f, 13f)),
        "shrimp" to Entry(85, Nutrition(84, 18f, 0.2f, 0.9f)),
        "tofu" to Entry(120, Nutrition(94, 10f, 2.3f, 5.3f)),
        "beans" to Entry(170, Nutrition(245, 15f, 45f, 0.9f, fiberGrams = 15f)),
        "oatmeal" to Entry(230, Nutrition(166, 5.9f, 28f, 3.6f, fiberGrams = 4f)),
        "pancake" to Entry(80, Nutrition(175, 5f, 22f, 7f)),
        "waffle" to Entry(75, Nutrition(218, 6f, 25f, 11f)),
        "donut" to Entry(60, Nutrition(253, 4f, 31f, 14f, sugarGrams = 12f)),
        "cookie" to Entry(25, Nutrition(120, 1.4f, 16f, 6f, sugarGrams = 9f)),
        "cake" to Entry(95, Nutrition(370, 4f, 53f, 16f, sugarGrams = 35f)),
        "chocolate" to Entry(30, Nutrition(155, 2f, 17f, 9f, sugarGrams = 14f)),
        "ice cream" to Entry(95, Nutrition(207, 3.5f, 24f, 11f, sugarGrams = 21f)),
        "coffee" to Entry(240, Nutrition(2, 0.3f, 0f, 0f)),
        "tea" to Entry(240, Nutrition(2, 0f, 0.5f, 0f)),
        "juice" to Entry(240, Nutrition(112, 1.7f, 26f, 0.5f, sugarGrams = 21f)),
        "smoothie" to Entry(300, Nutrition(190, 5f, 36f, 3f, sugarGrams = 28f)),
        "soda" to Entry(355, Nutrition(140, 0f, 39f, 0f, sugarGrams = 39f)),
        "water" to Entry(240, Nutrition(0, 0f, 0f, 0f))
    )

    /** Returns nutrition + portion estimate for a label, or a sane default. */
    fun lookup(label: String): Pair<Int, Nutrition> {
        val key = label.trim().lowercase()
        val entry = table[key] ?: table.entries.firstOrNull { key.contains(it.key) }?.value
        return if (entry != null) entry.portionGrams to entry.nutrition
        else 150 to Nutrition(200, 8f, 25f, 7f) // generic fallback
    }
}
