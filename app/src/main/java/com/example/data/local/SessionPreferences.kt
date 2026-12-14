package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "commons_session")

class SessionPreferences(private val context: Context) {
  private val activeUserIdKey = stringPreferencesKey("active_user_id")

  val activeUserIdFlow: Flow<String?> = context.sessionDataStore.data.map { prefs ->
    prefs[activeUserIdKey]?.takeIf { it.isNotBlank() }
  }

  suspend fun setActiveUserId(userId: String?) {
    context.sessionDataStore.edit { prefs ->
      if (userId.isNullOrBlank()) {
        prefs.remove(activeUserIdKey)
      } else {
        prefs[activeUserIdKey] = userId
      }
    }
  }
}
