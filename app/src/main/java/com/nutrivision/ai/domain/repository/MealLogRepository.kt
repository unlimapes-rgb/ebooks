package com.nutrivision.ai.domain.repository

import com.nutrivision.ai.domain.model.MealLog
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface MealLogRepository {
    fun observeAll(): Flow<List<MealLog>>
    fun observeForDate(date: LocalDate): Flow<List<MealLog>>
    suspend fun save(meal: MealLog): Long
    suspend fun delete(mealId: Long)
}
