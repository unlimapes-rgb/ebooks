package com.nutrivision.ai.presentation.scanner

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

/** Build a unique cache file path for a captured photo. */
fun newCaptureFile(context: Context): File {
    val ts = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    return File(context.cacheDir, "capture_$ts.jpg")
}

/** Suspend wrapper around CameraX's ImageCapture.takePicture. */
suspend fun ImageCapture.takePictureAsync(
    context: Context,
    file: File
): File = suspendCoroutine { cont ->
    val outputOpts = ImageCapture.OutputFileOptions.Builder(file).build()
    takePicture(
        outputOpts,
        androidx.core.content.ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                cont.resume(file)
            }
            override fun onError(e: ImageCaptureException) {
                cont.resumeWithException(e)
            }
        }
    )
}

/** Decode a saved capture file into a downscaled bitmap (long edge ≈ 640 px). */
fun File.decodeDownsampled(maxEdge: Int = 640): Bitmap {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(absolutePath, bounds)
    val ratio = maxOf(bounds.outWidth, bounds.outHeight).toFloat() / maxEdge
    val sample = ratio.toInt().coerceAtLeast(1)
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    return BitmapFactory.decodeFile(absolutePath, opts)
        ?: throw IllegalStateException("Could not decode bitmap at $absolutePath")
}

/** Read a URI from the gallery picker into a manageable bitmap. */
fun Context.bitmapFromUri(uri: Uri, maxEdge: Int = 640): Bitmap {
    val raw = if (Build.VERSION.SDK_INT >= 28) {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(contentResolver, uri)) { d, _, _ ->
            d.setTargetSampleSize(2)
        }
    } else {
        @Suppress("DEPRECATION")
        MediaStore.Images.Media.getBitmap(contentResolver, uri)
    }
    return raw.scaleToMaxEdge(maxEdge)
}

private fun Bitmap.scaleToMaxEdge(maxEdge: Int): Bitmap {
    val longest = maxOf(width, height)
    if (longest <= maxEdge) return this
    val scale = maxEdge.toFloat() / longest
    val matrix = Matrix().apply { postScale(scale, scale) }
    return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true)
}

/**
 * Convert a CameraX [ImageProxy] (YUV_420_888) into an ARGB_8888 [Bitmap].
 * Used by the live ImageAnalysis pipeline.
 */
fun ImageProxy.toBitmap(): Bitmap {
    val yBuffer = planes[0].buffer
    val uBuffer = planes[1].buffer
    val vBuffer = planes[2].buffer
    val ySize = yBuffer.remaining()
    val uSize = uBuffer.remaining()
    val vSize = vBuffer.remaining()
    val nv21 = ByteArray(ySize + uSize + vSize)
    yBuffer.get(nv21, 0, ySize)
    vBuffer.get(nv21, ySize, vSize)
    uBuffer.get(nv21, ySize + vSize, uSize)
    val yuvImage = android.graphics.YuvImage(
        nv21, android.graphics.ImageFormat.NV21, width, height, null
    )
    val out = ByteArrayOutputStream()
    yuvImage.compressToJpeg(android.graphics.Rect(0, 0, width, height), 75, out)
    val bytes = out.toByteArray()
    val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    val rotated = if (imageInfo.rotationDegrees != 0) {
        val m = Matrix().apply { postRotate(imageInfo.rotationDegrees.toFloat()) }
        Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
    } else bmp
    return rotated
}
