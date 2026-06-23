package com.findsmth.util

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.tasks.await

/**
 * Google ML Kit on-device image labeling.
 * Free, offline, no API key, well-calibrated for everyday objects.
 * Used as the primary on-device recognizer.
 */
class MlKitImageLabeler {

    private val client = ImageLabeling.getClient(
        ImageLabelerOptions.Builder()
            .setConfidenceThreshold(MIN_CONFIDENCE)
            .build()
    )

    suspend fun analyze(bitmap: Bitmap): List<ObjectLabel> {
        val image = InputImage.fromBitmap(bitmap, 0)
        val labels = client.process(image).await()
        return labels
            .map { ObjectLabel(text = it.text, confidence = it.confidence) }
            .filter { it.text.isNotBlank() }
            .sortedByDescending { it.confidence }
    }

    companion object {
        private const val MIN_CONFIDENCE = 0.30f
    }
}
