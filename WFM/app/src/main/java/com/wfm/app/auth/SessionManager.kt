package com.wfm.app.auth

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import com.wfm.app.util.dataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val LAST_ACTIVITY_KEY = longPreferencesKey("last_activity_timestamp")
        private val SESSION_START_KEY = longPreferencesKey("session_start_timestamp")
        private const val SESSION_TIMEOUT_MS = 30 * 60 * 1000L // 30 minutes inactivity
        private const val MAX_SESSION_MS = 12 * 60 * 60 * 1000L // 12 hours max session
    }

    suspend fun recordActivity() {
        context.dataStore.edit { prefs ->
            prefs[LAST_ACTIVITY_KEY] = System.currentTimeMillis()
        }
    }

    suspend fun startSession() {
        context.dataStore.edit { prefs ->
            prefs[SESSION_START_KEY] = System.currentTimeMillis()
            prefs[LAST_ACTIVITY_KEY] = System.currentTimeMillis()
        }
    }

    suspend fun isSessionValid(): Boolean {
        val lastActivity = context.dataStore.data.map { it[LAST_ACTIVITY_KEY] ?: 0L }.first()
        val sessionStart = context.dataStore.data.map { it[SESSION_START_KEY] ?: 0L }.first()
        val now = System.currentTimeMillis()

        if (now - lastActivity > SESSION_TIMEOUT_MS) return false
        if (now - sessionStart > MAX_SESSION_MS) return false
        return true
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(LAST_ACTIVITY_KEY)
            prefs.remove(SESSION_START_KEY)
        }
    }

    suspend fun getSessionRemainingMinutes(): Long {
        val lastActivity = context.dataStore.data.map { it[LAST_ACTIVITY_KEY] ?: 0L }.first()
        val remaining = SESSION_TIMEOUT_MS - (System.currentTimeMillis() - lastActivity)
        return (remaining / 60000).coerceAtLeast(0)
    }
}
