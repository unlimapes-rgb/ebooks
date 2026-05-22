package com.nutrivision.ai.data.repository

import com.nutrivision.ai.data.local.dao.MealLogDao
import com.nutrivision.ai.data.local.entity.MealLogEntity
import com.nutrivision.ai.domain.model.BoundingBox
import com.nutrivision.ai.domain.model.FoodItem
import com.nutrivision.ai.domain.model.MealLog
import com.nutrivision.ai.domain.model.Nutrition
import com.nutrivision.ai.domain.repository.MealLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import javax.inject.Inject

class MealLogRepositoryImpl @Inject constructor(
    private val dao: MealLogDao
) : MealLogRepository {

    private val json = Json { ignoreUnknownKeys = true }

    override fun observeAll(): Flow<List<MealLog>> =
        dao.observeAll().map { list -> list.map(::toDomain) }

    override fun observeForDate(date: LocalDate): Flow<List<MealLog>> {
        val zone = ZoneId.systemDefault()
        val start = date.atStartOfDay(zone).toEpochSecond()
        val end = date.plusDays(1).atStartOfDay(zone).toEpochSecond() - 1
        return dao.observeBetween(start, end).map { it.map(::toDomain) }
    }

    override suspend fun save(meal: MealLog): Long =
        dao.insert(toEntity(meal))

    override suspend fun delete(mealId: Long) = dao.delete(mealId)

    /* ---------- Mapping ---------- */

    private fun toEntity(meal: MealLog): MealLogEntity = MealLogEntity(
        id = meal.id,
        timestampEpochSeconds = meal.timestamp.toEpochSecond(ZoneOffset.UTC),
        photoPath = meal.photoPath,
        itemsJson = json.encodeToString(meal.items.map(::toDto)),
        notes = meal.notes
    )

    private fun toDomain(entity: MealLogEntity): MealLog = MealLog(
        id = entity.id,
        timestamp = LocalDateTime.ofEpochSecond(entity.timestampEpochSeconds, 0, ZoneOffset.UTC),
        photoPath = entity.photoPath,
        items = runCatching { json.decodeFromString<List<FoodItemDto>>(entity.itemsJson) }
            .getOrDefault(emptyList())
            .map(::fromDto),
        notes = entity.notes
    )

    /* DTOs purely for JSON-encoding food items inside the entity. */

    @Serializable
    private data class FoodItemDto(
        val name: String,
        val confidence: Float,
        val portionGrams: Int,
        val calories: Int,
        val protein: Float,
        val carbs: Float,
        val fat: Float,
        val fiber: Float,
        val sugar: Float,
        val bbox: BBoxDto? = null
    )

    @Serializable
    private data class BBoxDto(val x: Float, val y: Float, val w: Float, val h: Float)

    private fun toDto(item: FoodItem) = FoodItemDto(
        name = item.name,
        confidence = item.confidence,
        portionGrams = item.portionGrams,
        calories = item.nutrition.calories,
        protein = item.nutrition.proteinGrams,
        carbs = item.nutrition.carbsGrams,
        fat = item.nutrition.fatGrams,
        fiber = item.nutrition.fiberGrams,
        sugar = item.nutrition.sugarGrams,
        bbox = item.boundingBox?.let { BBoxDto(it.x, it.y, it.width, it.height) }
    )

    private fun fromDto(dto: FoodItemDto) = FoodItem(
        name = dto.name,
        confidence = dto.confidence,
        portionGrams = dto.portionGrams,
        nutrition = Nutrition(
            calories = dto.calories,
            proteinGrams = dto.protein,
            carbsGrams = dto.carbs,
            fatGrams = dto.fat,
            fiberGrams = dto.fiber,
            sugarGrams = dto.sugar
        ),
        boundingBox = dto.bbox?.let { BoundingBox(it.x, it.y, it.w, it.h) }
    )
}
