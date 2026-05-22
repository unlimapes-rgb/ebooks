package com.nutrivision.ai.data.repository

import android.graphics.Bitmap
import com.nutrivision.ai.data.ml.FoodClassifier
import com.nutrivision.ai.domain.model.FoodItem
import com.nutrivision.ai.domain.repository.FoodDetectionRepository
import com.nutrivision.ai.domain.util.AppResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class FoodDetectionRepositoryImpl @Inject constructor(
    private val classifier: FoodClassifier
) : FoodDetectionRepository {

    override suspend fun detect(bitmap: Bitmap): AppResult<List<FoodItem>> =
        withContext(Dispatchers.Default) {
            try {
                val items = classifier.classify(bitmap, topK = 5)
                if (items.isEmpty()) AppResult.Error("No food detected")
                else AppResult.Success(items)
            } catch (t: Throwable) {
                AppResult.Error(t.message ?: "Detection failed", t)
            }
        }

    override fun classifyFrame(bitmap: Bitmap): List<FoodItem> =
        classifier.classify(bitmap, topK = 1)
}
