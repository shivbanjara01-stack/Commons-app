package com.example.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

object AvatarStorage {
  private const val AVATAR_DIR = "avatars"
  private const val MAX_DIMENSION = 512

  suspend fun savePickedAvatar(
    context: Context,
    userId: String,
    sourceUri: Uri,
  ): Result<String> = withContext(Dispatchers.IO) {
    runCatching {
      val resolver = context.contentResolver
      val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      resolver.openInputStream(sourceUri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, boundsOptions)
      } ?: error("Unable to open selected image.")

      val sampleSize = calculateInSampleSize(
        width = boundsOptions.outWidth,
        height = boundsOptions.outHeight,
        reqSize = MAX_DIMENSION,
      )

      val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
      val decoded = resolver.openInputStream(sourceUri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, decodeOptions)
      } ?: error("Unable to decode selected image.")

      val squared = centerCropAndScale(decoded, MAX_DIMENSION)
      if (squared !== decoded) {
        decoded.recycle()
      }

      val dir = File(context.filesDir, AVATAR_DIR).apply { mkdirs() }
      // Remove previous custom avatar files for this user
      dir.listFiles()?.filter { it.name.startsWith("${userId}_") }?.forEach { it.delete() }

      val outFile = File(dir, "${userId}_${System.currentTimeMillis()}.jpg")
      FileOutputStream(outFile).use { fos ->
        squared.compress(Bitmap.CompressFormat.JPEG, 88, fos)
      }
      squared.recycle()
      outFile.absolutePath
    }
  }

  fun deleteAvatarFile(path: String?) {
    if (path.isNullOrBlank()) return
    runCatching {
      val file = File(path)
      if (file.exists()) file.delete()
    }
  }

  private fun calculateInSampleSize(width: Int, height: Int, reqSize: Int): Int {
    var inSampleSize = 1
    if (height > reqSize || width > reqSize) {
      val halfHeight = height / 2
      val halfWidth = width / 2
      while (halfHeight / inSampleSize >= reqSize && halfWidth / inSampleSize >= reqSize) {
        inSampleSize *= 2
      }
    }
    return max(1, inSampleSize)
  }

  private fun centerCropAndScale(source: Bitmap, targetSize: Int): Bitmap {
    val size = min(source.width, source.height)
    val xOffset = (source.width - size) / 2
    val yOffset = (source.height - size) / 2
    val scale = targetSize.toFloat() / size.toFloat()
    val matrix = Matrix().apply { postScale(scale, scale) }
    return Bitmap.createBitmap(source, xOffset, yOffset, size, size, matrix, true)
  }
}
