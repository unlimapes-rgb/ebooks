package com.nutrivision.ai.domain.usecase

import android.graphics.Bitmap
import com.nutrivision.ai.domain.repository.FoodDetectionRepository
import javax.inject.Inject

class DetectFoodUseCase @Inject constructor(
    private val repo: FoodDetectionRepository
) {
    suspend operator fun invoke(bitmap: Bitmap) = repo.detect(bitmap)
}
