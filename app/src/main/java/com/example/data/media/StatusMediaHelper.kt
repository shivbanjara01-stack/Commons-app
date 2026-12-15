package com.example.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

object StatusMediaHelper {
  private const val MAX_DIMENSION = 640
  private const val MAX_BASE64_LENGTH = 150_000

  suspend fun encodeStatusImage(
    context: Context,
    sourceUri: Uri,
  ): Result<String> = withContext(Dispatchers.IO) {
    runCatching {
      val resolver = context.contentResolver
      val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      resolver.openInputStream(sourceUri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, bounds)
      } ?: error("Unable to read selected image.")

      val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_DIMENSION)
      val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
      val decoded = resolver.openInputStream(sourceUri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, decodeOpts)
      } ?: error("Unable to decode selected image.")

      val scaled = scaleDownIfNeeded(decoded, MAX_DIMENSION)
      if (scaled !== decoded) {
        decoded.recycle()
      }

      var encoded = ""
      val qualities = listOf(72, 58, 44, 32)
      for (q in qualities) {
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, q, baos)
        val candidate = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        encoded = candidate
        if (candidate.length <= MAX_BASE64_LENGTH) {
          break
        }
      }
      scaled.recycle()
      require(encoded.length <= MAX_BASE64_LENGTH) {
        "Image is too large even after compression. Please pick a smaller image."
      }
      encoded
    }
  }

  fun decodeBase64Bytes(base64: String?): ByteArray? {
    if (base64.isNullOrBlank()) return null
    return runCatching { Base64.decode(base64, Base64.DEFAULT) }.getOrNull()
  }

  private fun calculateInSampleSize(width: Int, height: Int, reqSize: Int): Int {
    var inSampleSize = 1
    if (height > reqSize || width > reqSize) {
      val halfH = height / 2
      val halfW = width / 2
      while (halfH / inSampleSize >= reqSize && halfW / inSampleSize >= reqSize) {
        inSampleSize *= 2
      }
    }
    return max(1, inSampleSize)
  }

  private fun scaleDownIfNeeded(source: Bitmap, maxDim: Int): Bitmap {
    val maxSide = max(source.width, source.height)
    if (maxSide <= maxDim) return source
    val ratio = maxDim.toFloat() / maxSide.toFloat()
    val w = max(1, (source.width * ratio).toInt())
    val h = max(1, (source.height * ratio).toInt())
    return Bitmap.createScaledBitmap(source, w, h, true)
  }
}
