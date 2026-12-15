package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.media.LocalAudioMetadata
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.sessionDataStore by preferencesDataStore(name = "royal_preferences")

class SessionPreferences(private val context: Context) {
  private val darkThemeKey = booleanPreferencesKey("telegram_dark_theme")
  private val localSongsKey = stringPreferencesKey("local_imported_songs_json")
  private val favoriteSongsKey = stringSetPreferencesKey("favorite_song_ids")

  val darkThemeFlow: Flow<Boolean?> = context.sessionDataStore.data.map { prefs ->
    if (prefs.contains(darkThemeKey)) prefs[darkThemeKey] else null
  }

  suspend fun setDarkTheme(isDark: Boolean) {
    context.sessionDataStore.edit { prefs ->
      prefs[darkThemeKey] = isDark
    }
  }

  fun observeAvatarPath(userId: String): Flow<String?> {
    val key = stringPreferencesKey("avatar_path_$userId")
    return context.sessionDataStore.data.map { prefs ->
      prefs[key]?.takeIf { it.isNotBlank() }
    }
  }

  suspend fun setAvatarPath(userId: String, path: String?) {
    val key = stringPreferencesKey("avatar_path_$userId")
    context.sessionDataStore.edit { prefs ->
      if (path.isNullOrBlank()) {
        prefs.remove(key)
      } else {
        prefs[key] = path
      }
    }
  }

  val localSongsFlow: Flow<List<LocalAudioMetadata>> = context.sessionDataStore.data.map { prefs ->
    parseLocalSongsJson(prefs[localSongsKey].orEmpty())
  }

  suspend fun addLocalSongs(newSongs: List<LocalAudioMetadata>) {
    if (newSongs.isEmpty()) return
    context.sessionDataStore.edit { prefs ->
      val current = parseLocalSongsJson(prefs[localSongsKey].orEmpty())
      val existingUris = current.map { it.uriString }.toHashSet()
      val merged = current + newSongs.filter { it.uriString !in existingUris }
      prefs[localSongsKey] = encodeLocalSongsJson(merged)
    }
  }

  suspend fun removeLocalSong(songId: String) {
    context.sessionDataStore.edit { prefs ->
      val current = parseLocalSongsJson(prefs[localSongsKey].orEmpty())
      val updated = current.filterNot { it.id == songId }
      prefs[localSongsKey] = encodeLocalSongsJson(updated)
    }
  }

  val favoriteSongIdsFlow: Flow<Set<String>> = context.sessionDataStore.data.map { prefs ->
    prefs[favoriteSongsKey] ?: emptySet()
  }

  suspend fun toggleFavoriteSong(songId: String) {
    context.sessionDataStore.edit { prefs ->
      val current = prefs[favoriteSongsKey]?.toMutableSet() ?: mutableSetOf()
      if (!current.add(songId)) {
        current.remove(songId)
      }
      prefs[favoriteSongsKey] = current
    }
  }

  private fun parseLocalSongsJson(raw: String): List<LocalAudioMetadata> {
    if (raw.isBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val uri = obj.optString("uriString")
          if (uri.isBlank()) continue
          add(
            LocalAudioMetadata(
              id = obj.optString("id"),
              uriString = uri,
              title = obj.optString("title", "Device Track"),
              artist = obj.optString("artist", "My Device"),
              durationSec = obj.optInt("durationSec", 0),
            )
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  private fun encodeLocalSongsJson(list: List<LocalAudioMetadata>): String {
    val arr = JSONArray()
    list.forEach { item ->
      arr.put(
        JSONObject().apply {
          put("id", item.id)
          put("uriString", item.uriString)
          put("title", item.title)
          put("artist", item.artist)
          put("durationSec", item.durationSec)
        }
      )
    }
    return arr.toString()
  }
}
