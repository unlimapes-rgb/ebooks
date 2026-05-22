package com.nutrivision.ai.domain.repository

import com.nutrivision.ai.domain.model.Recipe
import com.nutrivision.ai.domain.util.AppResult

interface RecipeRepository {
    /** Generate recipes from a list of ingredient names using the AI backend. */
    suspend fun generateRecipes(ingredients: List<String>): AppResult<List<Recipe>>
}
