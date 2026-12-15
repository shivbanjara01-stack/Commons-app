package com.example.data.media

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

data class LocalAudioMetadata(
  val id: String,
  val uriString: String,
  val title: String,
  val artist: String,
  val durationSec: Int,
)

object LocalAudioImporter {
  private val audioExtensions = setOf("mp3", "m4a", "aac", "wav", "ogg", "flac", "opus", "wma")

  suspend fun importFromUris(
    context: Context,
    uris: List<Uri>,
  ): List<LocalAudioMetadata> = withContext(Dispatchers.IO) {
    uris.mapNotNull { uri ->
      takeReadPermission(context, uri)
      extractMetadata(context, uri)
    }
  }

  suspend fun importFromTreeUri(
    context: Context,
    treeUri: Uri,
  ): List<LocalAudioMetadata> = withContext(Dispatchers.IO) {
    takeReadPermission(context, treeUri)
    val results = mutableListOf<LocalAudioMetadata>()
    val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
    scanFolder(context, treeUri, rootDocId, results, maxFiles = 120)
    results
  }

  private fun scanFolder(
    context: Context,
    treeUri: Uri,
    parentDocId: String,
    out: MutableList<LocalAudioMetadata>,
    maxFiles: Int,
  ) {
    if (out.size >= maxFiles) return
    val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
    val projection = arrayOf(
      DocumentsContract.Document.COLUMN_DOCUMENT_ID,
      DocumentsContract.Document.COLUMN_DISPLAY_NAME,
      DocumentsContract.Document.COLUMN_MIME_TYPE,
    )
    runCatching {
      context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
        val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
        val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
        val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)

        while (cursor.moveToNext() && out.size < maxFiles) {
          val docId = if (idIdx >= 0) cursor.getString(idIdx).orEmpty() else continue
          val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else ""
          val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx).orEmpty() else ""

          if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
            scanFolder(context, treeUri, docId, out, maxFiles)
          } else {
            val ext = name.substringAfterLast('.', "").lowercase()
            if (mime.startsWith("audio/") || ext in audioExtensions) {
              val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
              extractMetadata(context, docUri, fallbackName = name)?.let(out::add)
            }
          }
        }
      }
    }
  }

  private fun takeReadPermission(context: Context, uri: Uri) {
    runCatching {
      context.contentResolver.takePersistableUriPermission(
        uri,
        Intent.FLAG_GRANT_READ_URI_PERMISSION,
      )
    }
  }

  private fun extractMetadata(
    context: Context,
    uri: Uri,
    fallbackName: String? = null,
  ): LocalAudioMetadata? {
    val fileName = fallbackName?.takeIf { it.isNotBlank() } ?: queryDisplayName(context, uri)
    val retriever = MediaMetadataRetriever()
    return try {
      retriever.setDataSource(context, uri)
      val metaTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)?.trim()
      val metaArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)?.trim()
      val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L

      val cleanFileTitle = fileName
        .substringBeforeLast('.')
        .replace('_', ' ')
        .trim()
        .ifBlank { "Device Track" }

      LocalAudioMetadata(
        id = "local_${UUID.nameUUIDFromBytes(uri.toString().toByteArray())}",
        uriString = uri.toString(),
        title = metaTitle?.takeIf { it.isNotBlank() } ?: cleanFileTitle,
        artist = metaArtist?.takeIf { it.isNotBlank() } ?: "My Device",
        durationSec = (durationMs / 1000L).toInt().coerceAtLeast(1),
      )
    } catch (_: Exception) {
      val cleanFileTitle = fileName
        .substringBeforeLast('.')
        .replace('_', ' ')
        .trim()
        .ifBlank { "Audio Track" }
      LocalAudioMetadata(
        id = "local_${UUID.nameUUIDFromBytes(uri.toString().toByteArray())}",
        uriString = uri.toString(),
        title = cleanFileTitle,
        artist = "My Device",
        durationSec = 0,
      )
    } finally {
      runCatching { retriever.release() }
    }
  }

  private fun queryDisplayName(context: Context, uri: Uri): String {
    return runCatching {
      context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
          val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
          if (idx >= 0) cursor.getString(idx).orEmpty() else ""
        } else ""
      }.orEmpty()
    }.getOrDefault("")
  }
}
