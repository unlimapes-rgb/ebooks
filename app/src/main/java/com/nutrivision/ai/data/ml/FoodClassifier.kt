package com.nutrivision.ai.data.ml

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.nutrivision.ai.domain.model.FoodItem
import com.nutrivision.ai.domain.model.Nutrition
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.common.FileUtil
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.exp

/**
 * On-device food classifier backed by TensorFlow Lite.
 *
 * Expected model contract:
 *   - Input: 224x224x3 uint8 or float32 image, NHWC
 *   - Output: 1xN logits/softmax over food classes (N matches food_labels.txt)
 *
 * Drop a compatible `.tflite` file at:
 *   `app/src/main/assets/food_classifier.tflite`
 *
 * If the model file is missing the classifier falls back to a deterministic
 * pseudo-detector based on the average color of the frame. That keeps the UI
 * usable during development. Replace with a real model (e.g. Food-101 fine-
 * tuned MobileNetV2) before release.
 */
@Singleton
class FoodClassifier @Inject constructor(
    private val context: Context
) {
    private val labels: List<String> by lazy {
        runCatching { FileUtil.loadLabels(context, LABELS_PATH) }
            .getOrElse {
                Log.w(TAG, "Could not load labels: ${it.message}")
                emptyList()
            }
    }

    private val interpreter: Interpreter? by lazy { loadInterpreter() }

    private val imageProcessor by lazy {
        ImageProcessor.Builder()
            .add(ResizeOp(INPUT_SIZE, INPUT_SIZE, ResizeOp.ResizeMethod.BILINEAR))
            .build()
    }

    private fun loadInterpreter(): Interpreter? = try {
        val model = FileUtil.loadMappedFile(context, MODEL_PATH)
        Interpreter(model, Interpreter.Options().apply { setNumThreads(NUM_THREADS) })
    } catch (e: IOException) {
        Log.w(TAG, "TFLite model '$MODEL_PATH' not found - using fallback classifier. " +
                "Place a real model at app/src/main/assets/$MODEL_PATH.")
        null
    } catch (t: Throwable) {
        Log.e(TAG, "Failed to load TFLite interpreter", t)
        null
    }

    /**
     * Classify a bitmap and return the top-K detections enriched with
     * nutrition estimates from [NutritionDatabase].
     */
    fun classify(bitmap: Bitmap, topK: Int = 3): List<FoodItem> {
        val interp = interpreter
        return if (interp != null && labels.isNotEmpty()) {
            runRealModel(interp, bitmap, topK)
        } else {
            runFallback(bitmap, topK)
        }
    }

    private fun runRealModel(interp: Interpreter, bitmap: Bitmap, topK: Int): List<FoodItem> {
        return try {
            val tensorImage = TensorImage.fromBitmap(bitmap.toArgb8888())
            val processed = imageProcessor.process(tensorImage)

            val outputShape = interp.getOutputTensor(0).shape() // e.g. [1, N]
            val outputType = interp.getOutputTensor(0).dataType()
            val outputBuffer = TensorBuffer.createFixedSize(outputShape, outputType)

            interp.run(processed.buffer, outputBuffer.buffer.rewind())

            val scores = softmaxIfNeeded(outputBuffer.floatArray)
            scores
                .mapIndexed { idx, score -> idx to score }
                .sortedByDescending { it.second }
                .take(topK)
                .filter { it.second > MIN_CONFIDENCE }
                .mapNotNull { (idx, score) ->
                    val label = labels.getOrNull(idx) ?: return@mapNotNull null
                    buildFoodItem(label, score)
                }
        } catch (t: Throwable) {
            Log.e(TAG, "Inference failed; falling back", t)
            runFallback(bitmap, topK)
        }
    }

    /**
     * Deterministic fallback. Picks 1-2 plausible foods based on the
     * dominant hue of the frame. Confidence is clamped to <0.6 so the UI
     * surfaces uncertainty.
     */
    private fun runFallback(bitmap: Bitmap, topK: Int): List<FoodItem> {
        val hue = bitmap.dominantHue()
        val candidates = when {
            hue in 20..50 -> listOf("burger", "pizza", "fries")            // warm orange/yellow
            hue in 50..80 -> listOf("banana", "cheese", "pancake")          // yellow
            hue in 80..160 -> listOf("salad", "broccoli", "spinach")        // green
            hue in 160..220 -> listOf("smoothie", "yogurt", "milk")         // blue/teal
            hue in 220..280 -> listOf("grapes", "ice cream", "chocolate")   // purple/violet
            else -> listOf("apple", "tomato", "strawberry")                  // red
        }
        return candidates.take(topK).mapIndexed { i, label ->
            buildFoodItem(label, confidence = 0.55f - i * 0.1f)
        }
    }

    private fun buildFoodItem(label: String, confidence: Float): FoodItem {
        val (portion, nutrition) = NutritionDatabase.lookup(label)
        return FoodItem(
            name = label.replaceFirstChar { it.titlecase() },
            confidence = confidence.coerceIn(0f, 1f),
            portionGrams = portion,
            nutrition = scaleNutrition(nutrition, confidence)
        )
    }

    private fun scaleNutrition(n: Nutrition, confidence: Float): Nutrition {
        // We don't actually scale nutrition by confidence - just return the
        // canonical value. Hook left here for future portion estimation.
        return n
    }

    private fun softmaxIfNeeded(raw: FloatArray): FloatArray {
        val sum = raw.sum()
        // If output already looks like probabilities (sums ~1, all in [0,1])
        // use it as-is. Otherwise apply softmax.
        val looksNormalized = sum in 0.95f..1.05f && raw.all { it in 0f..1f }
        if (looksNormalized) return raw
        val max = raw.max()
        val exps = FloatArray(raw.size) { exp((raw[it] - max).toDouble()).toFloat() }
        val total = exps.sum().coerceAtLeast(1e-6f)
        return FloatArray(raw.size) { exps[it] / total }
    }

    fun close() {
        interpreter?.close()
    }

    companion object {
        private const val TAG = "FoodClassifier"
        private const val MODEL_PATH = "food_classifier.tflite"
        private const val LABELS_PATH = "food_labels.txt"
        private const val INPUT_SIZE = 224
        private const val NUM_THREADS = 4
        private const val MIN_CONFIDENCE = 0.05f
    }
}

/* ---------- Bitmap helpers (kept private to this file) ---------- */

private fun Bitmap.toArgb8888(): Bitmap =
    if (config == Bitmap.Config.ARGB_8888) this
    else copy(Bitmap.Config.ARGB_8888, false)

/**
 * Compute an approximate dominant hue (0-360) by sampling a 16x16 grid of
 * pixels and averaging in HSV space. Cheap, allocation-light, and good
 * enough for the fallback classifier.
 */
private fun Bitmap.dominantHue(): Int {
    val sample = 16
    val hsv = FloatArray(3)
    var hueSum = 0f
    var weightSum = 0f
    for (y in 0 until sample) {
        for (x in 0 until sample) {
            val px = getPixel(width * x / sample, height * y / sample)
            android.graphics.Color.colorToHSV(px, hsv)
            // Weight by saturation so washed-out pixels don't dominate.
            val w = hsv[1]
            hueSum += hsv[0] * w
            weightSum += w
        }
    }
    return if (weightSum < 0.01f) 0 else (hueSum / weightSum).toInt()
}
