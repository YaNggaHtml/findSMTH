package com.findsmth.util

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object ImageLabeler {

  private var classifier: TfliteImageClassifier? = null
  private val mlKit by lazy { MlKitImageLabeler() }

  fun init(context: Context) {
    if (classifier == null) {
      classifier = runCatching { TfliteImageClassifier(context.applicationContext) }.getOrNull()
    }
  }

  suspend fun analyze(photoPath: String): List<ObjectLabel> = withContext(Dispatchers.Default) {
    deliberateLabels(photoPath)
  }

  /** Full deliberation pipeline (4 thinking steps). */
  suspend fun deliberateLabels(
    photoPath: String,
    onStatus: suspend (String) -> Unit = {}
  ): List<ObjectLabel> = withContext(Dispatchers.Default) {
    val file = File(photoPath)
    if (!file.exists()) throw IllegalStateException("PHOTO_NOT_FOUND")
    VisionReasoner.deliberate(photoPath, onStatus)
  }

  suspend fun analyzeTflite(photoPath: String): List<ObjectLabel> = withContext(Dispatchers.Default) {
    val file = File(photoPath)
    if (!file.exists()) throw IllegalStateException("PHOTO_NOT_FOUND")
    runCatching { analyzeWithTflite(photoPath) }.getOrDefault(emptyList())
  }

  suspend fun analyzeMlKit(photoPath: String): List<ObjectLabel> = withContext(Dispatchers.Default) {
    val file = File(photoPath)
    if (!file.exists()) throw IllegalStateException("PHOTO_NOT_FOUND")
    runCatching {
      val bitmap = ImagePreprocessor.decodeOriented(photoPath, maxSide = 1024)
      try {
        mlKit.analyze(bitmap)
      } finally {
        bitmap.recycle()
      }
    }.getOrDefault(emptyList())
  }

  /**
   * Multi-view Test-Time Augmentation for higher accuracy (slower but more precise):
   * center crop, its horizontal flip, a tighter center crop, and the full squashed frame.
   * Probabilities are averaged across all views.
   */
  private fun analyzeWithTflite(photoPath: String): List<ObjectLabel> {
    val clf = classifier ?: return emptyList()
    val base = ImagePreprocessor.decodeOriented(photoPath, maxSide = 1024)
    val size = clf.inputSize
    val views = ArrayList<android.graphics.Bitmap>(4)
    try {
      val full = ImagePreprocessor.centerCropResize(base, cropFraction = 1.0f, size = size)
      views.add(full)
      views.add(ImagePreprocessor.flipHorizontal(full))
      views.add(ImagePreprocessor.centerCropResize(base, cropFraction = 0.85f, size = size))
      views.add(ImagePreprocessor.squashResize(base, size = size))

      val passes = views.map { clf.classify(it, topK = 40) }
      return LabelMerger.average(passes)
    } finally {
      views.forEach { if (it !== base) it.recycle() }
      base.recycle()
    }
  }

  fun labelsToDescription(labels: List<ObjectLabel>): String =
    labels.joinToString(", ") { label ->
      "${label.text} (${(label.confidence * 100).toInt()}%)"
    }

  fun primaryHint(labels: List<ObjectLabel>): String =
    ObjectRecognizer.pickBestLabel(labels)?.text ?: labels.firstOrNull()?.text ?: "unknown item"
}
