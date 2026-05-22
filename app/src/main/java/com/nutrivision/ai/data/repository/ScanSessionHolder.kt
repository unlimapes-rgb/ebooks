package com.nutrivision.ai.data.repository

import com.nutrivision.ai.domain.model.FoodItem
import com.nutrivision.ai.domain.model.Recipe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Holds the most recent scan output so that:
 *   - Scanner → Results can pass detections without bundling them into a route arg
 *   - Results → Recipes can reuse the same item list for recipe generation
 *
 * Kept deliberately tiny. Anything more durable belongs in [MealLogRepository].
 */
@Singleton
class ScanSessionHolder @Inject constructor() {

    private val _items = MutableStateFlow<List<FoodItem>>(emptyList())
    val items: StateFlow<List<FoodItem>> = _items.asStateFlow()

    private val _recipes = MutableStateFlow<List<Recipe>>(emptyList())
    val recipes: StateFlow<List<Recipe>> = _recipes.asStateFlow()

    private val _photoPath = MutableStateFlow<String?>(null)
    val photoPath: StateFlow<String?> = _photoPath.asStateFlow()

    fun setDetection(items: List<FoodItem>, photoPath: String?) {
        _items.value = items
        _photoPath.value = photoPath
        _recipes.value = emptyList() // invalidate stale recipes
    }

    fun setRecipes(recipes: List<Recipe>) {
        _recipes.value = recipes
    }

    fun clear() {
        _items.value = emptyList()
        _recipes.value = emptyList()
        _photoPath.value = null
    }
}
