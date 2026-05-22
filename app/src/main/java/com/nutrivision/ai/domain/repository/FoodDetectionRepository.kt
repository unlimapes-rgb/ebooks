package com.nutrivision.ai.domain.repository

import android.graphics.Bitmap
import com.nutrivision.ai.domain.model.FoodItem
import com.nutrivision.ai.domain.util.AppResult

/**
 * Detects food items from a still image (camera capture or gallery pick) or
 * from a live camera frame. Implementations may use TFLite, ML Kit, or a
 * remote vision API.
 */
interface FoodDetectionRepository {
    /** Run detection on a single bitmap. Returns one or more recognized foods. */
    suspend fun detect(bitmap: Bitmap): AppResult<List<FoodItem>>

    /**
     * Lightweight, synchronous classifier suitable for ImageAnalysis frames.
     * Implementations should be fast (<50ms per call) and free of allocations
     * in the hot path.
     */
    fun classifyFrame(bitmap: Bitmap): List<FoodItem>
}
