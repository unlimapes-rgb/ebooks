package com.nutrivision.ai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Persisted meal log. The list of [FoodItem]s is serialized to JSON in
 * [itemsJson] to keep the schema flat. For larger projects you'd split this
 * into a `meal_log` ↔ `food_item` 1:N relation; for an MVP this is fine.
 */
@Entity(tableName = "meal_logs")
data class MealLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampEpochSeconds: Long,
    val photoPath: String?,
    val itemsJson: String,
    val notes: String?
)
