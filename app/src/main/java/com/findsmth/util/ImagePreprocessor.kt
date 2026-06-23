package com.findsmth.util

import android.graphics.Bitmap
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.max

object ImagePreprocessor {

  fun decodeForInference(photoPath: String, targetSize: Int): Bitmap {
    val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
    android.graphics.BitmapFactory.decodeFile(photoPath, bounds)

    val decodeOptions = android.graphics.BitmapFactory.Options().apply {
      inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, 1600)
      inPreferredConfig = Bitmap.Config.ARGB_8888
    }

    var bitmap = android.graphics.BitmapFactory.decodeFile(photoPath, decodeOptions)
      ?: throw IllegalStateException("Cannot decode image")

    return try {
      val rotation = exifRotationDegrees(photoPath)
      if (rotation != 0) {
        val matrix = android.graphics.Matrix().apply { postRotate(rotation.toFloat()) }
        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (rotated !== bitmap) bitmap.recycle()
        bitmap = rotated
      }

      val squared = centerCropSquare(bitmap)
      if (squared !== bitmap) bitmap.recycle()

      if (squared.width != targetSize || squared.height != targetSize) {
        val scaled = Bitmap.createScaledBitmap(squared, targetSize, targetSize, true)
        if (scaled !== squared) squared.recycle()
        scaled
      } else {
        squared
      }
    } catch (e: Exception) {
      bitmap.recycle()
      throw e
    }
  }

  /** Decodes a full (downsampled) bitmap with EXIF rotation, no square crop — for ML Kit. */
  fun decodeOriented(photoPath: String, maxSide: Int = 1024): Bitmap {
    val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
    android.graphics.BitmapFactory.decodeFile(photoPath, bounds)

    val decodeOptions = android.graphics.BitmapFactory.Options().apply {
      inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxSide)
      inPreferredConfig = Bitmap.Config.ARGB_8888
    }

    var bitmap = android.graphics.BitmapFactory.decodeFile(photoPath, decodeOptions)
      ?: throw IllegalStateException("Cannot decode image")

    val rotation = exifRotationDegrees(photoPath)
    if (rotation != 0) {
      val matrix = android.graphics.Matrix().apply { postRotate(rotation.toFloat()) }
      val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
      if (rotated !== bitmap) bitmap.recycle()
      bitmap = rotated
    }
    return bitmap
  }

  /** UINT8 input [0..255] per channel — for quantized EfficientNet models. */
  fun bitmapToRgbByteBuffer(bitmap: Bitmap): ByteBuffer {
    val width = bitmap.width
    val height = bitmap.height
    val buffer = ByteBuffer.allocateDirect(width * height * 3)
    buffer.order(ByteOrder.nativeOrder())

    val pixels = IntArray(width * height)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

    for (pixel in pixels) {
      buffer.put(((pixel shr 16) and 0xFF).toByte())
      buffer.put(((pixel shr 8) and 0xFF).toByte())
      buffer.put((pixel and 0xFF).toByte())
    }
    buffer.rewind()
    return buffer
  }

  /** FLOAT32 input normalized to [-1, 1] — mean 127.5, std 127.5. */
  fun bitmapToFloatByteBuffer(bitmap: Bitmap): ByteBuffer {
    val width = bitmap.width
    val height = bitmap.height
    val buffer = ByteBuffer.allocateDirect(width * height * 3 * 4)
    buffer.order(ByteOrder.nativeOrder())

    val pixels = IntArray(width * height)
    bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

    for (pixel in pixels) {
      buffer.putFloat((((pixel shr 16) and 0xFF) - 127.5f) / 127.5f)
      buffer.putFloat((((pixel shr 8) and 0xFF) - 127.5f) / 127.5f)
      buffer.putFloat(((pixel and 0xFF) - 127.5f) / 127.5f)
    }
    buffer.rewind()
    return buffer
  }

  /** Center crop by [cropFraction] of the shorter side, then resize to [size]×[size]. */
  fun centerCropResize(src: Bitmap, cropFraction: Float, size: Int): Bitmap {
    val side = (minOf(src.width, src.height) * cropFraction).toInt().coerceAtLeast(1)
    val x = (src.width - side) / 2
    val y = (src.height - side) / 2
    val cropped = Bitmap.createBitmap(src, x, y, side, side)
    val scaled = Bitmap.createScaledBitmap(cropped, size, size, true)
    if (scaled !== cropped) cropped.recycle()
    return scaled
  }

  /** Resize the whole image to [size]×[size] ignoring aspect ratio (no crop). */
  fun squashResize(src: Bitmap, size: Int): Bitmap =
    Bitmap.createScaledBitmap(src, size, size, true)

  fun flipHorizontal(bitmap: Bitmap): Bitmap {
    val matrix = android.graphics.Matrix().apply { preScale(-1f, 1f) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
  }

  private fun centerCropSquare(bitmap: Bitmap): Bitmap {
    val side = minOf(bitmap.width, bitmap.height)
    if (bitmap.width == bitmap.height) return bitmap
    val x = (bitmap.width - side) / 2
    val y = (bitmap.height - side) / 2
    return Bitmap.createBitmap(bitmap, x, y, side, side)
  }

  private fun exifRotationDegrees(photoPath: String): Int {
    return try {
      val exif = androidx.exifinterface.media.ExifInterface(photoPath)
      when (exif.getAttributeInt(
        androidx.exifinterface.media.ExifInterface.TAG_ORIENTATION,
        androidx.exifinterface.media.ExifInterface.ORIENTATION_NORMAL
      )) {
        androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_90 -> 90
        androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_180 -> 180
        androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_270 -> 270
        else -> 0
      }
    } catch (_: Exception) {
      0
    }
  }

  private fun calculateInSampleSize(width: Int, height: Int, maxSide: Int): Int {
    if (width <= 0 || height <= 0) return 1
    var inSampleSize = 1
    var halfWidth = width
    var halfHeight = height
    while (halfWidth / inSampleSize > maxSide || halfHeight / inSampleSize > maxSide) {
      inSampleSize *= 2
    }
    return max(1, inSampleSize)
  }
}
