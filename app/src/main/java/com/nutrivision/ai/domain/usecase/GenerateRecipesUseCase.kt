package com.nutrivision.ai.domain.usecase

import com.nutrivision.ai.domain.repository.RecipeRepository
import javax.inject.Inject

class GenerateRecipesUseCase @Inject constructor(
    private val repo: RecipeRepository
) {
    suspend operator fun invoke(ingredients: List<String>) = repo.generateRecipes(ingredients)
}
