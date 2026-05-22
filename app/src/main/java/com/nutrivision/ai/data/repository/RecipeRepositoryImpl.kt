package com.nutrivision.ai.data.repository

import com.nutrivision.ai.data.remote.AiClient
import com.nutrivision.ai.domain.model.Difficulty
import com.nutrivision.ai.domain.model.Nutrition
import com.nutrivision.ai.domain.model.Recipe
import com.nutrivision.ai.domain.repository.RecipeRepository
import com.nutrivision.ai.domain.util.AppResult
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.util.UUID
import javax.inject.Inject

class RecipeRepositoryImpl @Inject constructor(
    private val ai: AiClient
) : RecipeRepository {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    override suspend fun generateRecipes(ingredients: List<String>): AppResult<List<Recipe>> {
        if (ingredients.isEmpty()) return AppResult.Error("No ingredients provided")
        if (!ai.hasAnyKey) return AppResult.Success(stubRecipes(ingredients))

        return try {
            val raw = ai.complete(
                systemPrompt = SYSTEM_PROMPT,
                userPrompt = userPrompt(ingredients),
                json = true
            )
            AppResult.Success(parseRecipes(raw))
        } catch (t: Throwable) {
            AppResult.Error(t.message ?: "Failed to generate recipes", t)
        }
    }

    private fun userPrompt(ingredients: List<String>): String = buildString {
        append("Suggest 4 quick recipes I can make with: ")
        append(ingredients.joinToString(", "))
        append(
            ". Respond ONLY with a JSON object of the form " +
                "{\"recipes\":[{\"title\":string,\"description\":string," +
                "\"ingredients\":[string],\"steps\":[string]," +
                "\"cook_time_minutes\":int,\"difficulty\":\"EASY|MEDIUM|HARD\"," +
                "\"servings\":int,\"calories\":int,\"protein_g\":number," +
                "\"carbs_g\":number,\"fat_g\":number}]}."
        )
    }

    private fun parseRecipes(raw: String): List<Recipe> {
        val cleaned = raw.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        val root = try {
            json.parseToJsonElement(cleaned).jsonObject
        } catch (e: SerializationException) {
            throw IllegalStateException("Could not parse AI JSON response", e)
        }
        val arr = root["recipes"] as? JsonArray
            ?: throw IllegalStateException("Missing 'recipes' array")

        return arr.mapNotNull { el ->
            runCatching { el.jsonObject.toRecipe() }.getOrNull()
        }
    }

    private fun JsonObject.toRecipe(): Recipe {
        fun str(key: String) = this[key]?.jsonPrimitive?.contentOrNull.orEmpty()
        fun int(key: String, def: Int = 0) = this[key]?.jsonPrimitive?.intOrNull ?: def
        fun flt(key: String, def: Float = 0f) = this[key]?.jsonPrimitive?.floatOrNull ?: def
        fun list(key: String) = (this[key] as? JsonArray)
            ?.mapNotNull { it.jsonPrimitive.contentOrNull }
            .orEmpty()

        val difficulty = runCatching {
            Difficulty.valueOf(str("difficulty").uppercase())
        }.getOrDefault(Difficulty.EASY)

        return Recipe(
            id = UUID.randomUUID().toString(),
            title = str("title"),
            description = str("description"),
            ingredients = list("ingredients"),
            steps = list("steps"),
            cookTimeMinutes = int("cook_time_minutes", def = 20),
            difficulty = difficulty,
            servings = int("servings", def = 2),
            estimatedNutrition = Nutrition(
                calories = int("calories", def = 350),
                proteinGrams = flt("protein_g", def = 15f),
                carbsGrams = flt("carbs_g", def = 40f),
                fatGrams = flt("fat_g", def = 12f)
            )
        )
    }

    /** Used when no API key is configured so the UI still has content. */
    private fun stubRecipes(ingredients: List<String>): List<Recipe> {
        val joined = ingredients.joinToString(", ")
        return listOf(
            Recipe(
                id = UUID.randomUUID().toString(),
                title = "Simple ${ingredients.first().replaceFirstChar { it.titlecase() }} Bowl",
                description = "A 15-minute one-bowl meal using $joined.",
                ingredients = ingredients + listOf("olive oil", "salt", "pepper"),
                steps = listOf(
                    "Wash and chop the ingredients.",
                    "Heat olive oil in a pan over medium heat.",
                    "Add ingredients and cook 8-10 minutes until tender.",
                    "Season with salt and pepper, then serve."
                ),
                cookTimeMinutes = 15,
                difficulty = Difficulty.EASY,
                servings = 2,
                estimatedNutrition = Nutrition(320, 14f, 38f, 11f)
            )
        )
    }

    private companion object {
        const val SYSTEM_PROMPT =
            "You are a friendly chef. You suggest healthy, easy recipes from " +
            "available ingredients. Always reply with valid JSON only."
    }
}
