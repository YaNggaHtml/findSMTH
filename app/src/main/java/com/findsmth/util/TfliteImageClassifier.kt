package com.findsmth.util

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

/**
 * ImageNet-1k classifier — EfficientNet-Lite4 int8 (~80% top-1, 1000 fine-grained classes).
 * Distinguishes specific objects (computer keyboard, coffee mug, cellular telephone, etc.).
 * Fully offline, no API limits.
 */
class TfliteImageClassifier(context: Context) {

  private val interpreter: Interpreter
  private val labels: List<String>
  private val inputDataType: DataType
  private val outputDataType: DataType
  private val numClasses: Int
  private val outputScale: Float
  private val outputZeroPoint: Int
  private val labelOffset: Int

  /** Model's expected square input side (e.g. 260 for EfficientNet-Lite2). */
  val inputSize: Int

  init {
    val model = loadModelFile(context, resolveModelAsset(context))
    interpreter = Interpreter(model, Interpreter.Options().apply { numThreads = 4 })
    labels = context.assets.open(LABELS_ASSET).bufferedReader().readLines()
      .map { it.trim() }
      .filter { it.isNotEmpty() }

    val inputTensor = interpreter.getInputTensor(0)
    inputDataType = inputTensor.dataType()
    inputSize = inputTensor.shape()[1]

    val outputTensor = interpreter.getOutputTensor(0)
    outputDataType = outputTensor.dataType()
    numClasses = outputTensor.shape().last()
    val qp = outputTensor.quantizationParams()
    outputScale = qp.scale
    outputZeroPoint = qp.zeroPoint

    // labels.txt may include a leading "background" entry that the model does not output.
    labelOffset = (labels.size - numClasses).coerceIn(0, 1)
  }

  fun classify(bitmap: Bitmap, topK: Int = 20): List<ObjectLabel> {
    val probabilities = runInference(bitmap)
    return toLabels(probabilities, topK)
  }

  private fun runInference(bitmap: Bitmap): FloatArray {
    val input = prepareInput(bitmap)
    return when (outputDataType) {
      DataType.UINT8, DataType.INT8 -> {
        val output = Array(1) { ByteArray(numClasses) }
        interpreter.run(input, output)
        FloatArray(numClasses) { index ->
          dequantize(output[0][index], outputScale, outputZeroPoint)
        }
      }
      else -> {
        val output = Array(1) { FloatArray(numClasses) }
        interpreter.run(input, output)
        output[0].copyOf()
      }
    }
  }

  private fun prepareInput(bitmap: Bitmap): ByteBuffer {
    val sized = if (bitmap.width != inputSize || bitmap.height != inputSize) {
      Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)
    } else {
      bitmap
    }
    val buffer = when (inputDataType) {
      DataType.FLOAT32 -> ImagePreprocessor.bitmapToFloatByteBuffer(sized)
      else -> ImagePreprocessor.bitmapToRgbByteBuffer(sized)
    }
    if (sized !== bitmap) sized.recycle()
    return buffer
  }

  private fun dequantize(value: Byte, scale: Float, zeroPoint: Int): Float {
    if (scale == 0f) return (value.toInt() and 0xFF) / 255f
    return ((value.toInt() and 0xFF) - zeroPoint) * scale
  }

  private fun toLabels(probabilities: FloatArray, topK: Int): List<ObjectLabel> {
    return probabilities.indices
      .mapNotNull { index ->
        val labelIndex = index + labelOffset
        if (labelIndex !in labels.indices) return@mapNotNull null
        val text = labels[labelIndex]
        if (text.isBlank() || text == "background") return@mapNotNull null
        ObjectLabel(text = text, confidence = probabilities[index].coerceIn(0f, 1f))
      }
      .sortedByDescending { it.confidence }
      .take(topK)
  }

  fun close() {
    interpreter.close()
  }

  companion object {
    const val MODEL_NAME = "EfficientNet-Lite4"
    private const val LABELS_ASSET = "models/labels.txt"

    private val MODEL_CANDIDATES = listOf(
      "models/efficientnet_lite4_int8.tflite",
      "models/efficientnet_lite2_int8.tflite"
    )

    private fun resolveModelAsset(context: Context): String {
      for (path in MODEL_CANDIDATES) {
        if (assetExists(context, path)) return path
      }
      return MODEL_CANDIDATES.first()
    }

    private fun assetExists(context: Context, path: String): Boolean =
      runCatching {
        context.assets.openFd(path).close()
        true
      }.getOrDefault(false)

    private fun loadModelFile(context: Context, assetPath: String): MappedByteBuffer {
      val fileDescriptor = context.assets.openFd(assetPath)
      FileInputStream(fileDescriptor.fileDescriptor).use { inputStream ->
        return inputStream.channel.map(
          FileChannel.MapMode.READ_ONLY,
          fileDescriptor.startOffset,
          fileDescriptor.declaredLength
        )
      }
    }
  }
}
