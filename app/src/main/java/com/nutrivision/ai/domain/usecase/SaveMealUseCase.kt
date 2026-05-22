package com.nutrivision.ai.domain.usecase

import com.nutrivision.ai.domain.model.MealLog
import com.nutrivision.ai.domain.repository.MealLogRepository
import javax.inject.Inject

class SaveMealUseCase @Inject constructor(
    private val repo: MealLogRepository
) {
    suspend operator fun invoke(meal: MealLog): Long = repo.save(meal)
}
