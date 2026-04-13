package com.example.mindmuscle.data.local

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _currentUserId = MutableStateFlow(prefs.getString(KEY_USER_ID, null))
    val currentUserIdFlow: StateFlow<String?> = _currentUserId.asStateFlow()

    fun saveSession(userId: String, email: String, isGuest: Boolean) {
        prefs.edit()
            .putString(KEY_USER_ID, userId)
            .putString(KEY_EMAIL, email)
            .putBoolean(KEY_LOGGED_IN, true)
            .putBoolean(KEY_GUEST, isGuest)
            .apply()
        _currentUserId.value = userId
    }

    fun getCurrentUserId(): String? = _currentUserId.value ?: prefs.getString(KEY_USER_ID, null)

    fun getCurrentEmail(): String? = prefs.getString(KEY_EMAIL, null)

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_LOGGED_IN, false)

    fun isGuest(): Boolean = prefs.getBoolean(KEY_GUEST, false)

    fun markAsNewUser() {
        prefs.edit()
            .putBoolean(KEY_IS_NEW_USER, true)
            .putLong(KEY_NEW_USER_SINCE_MS, System.currentTimeMillis())
            .apply()
    }

    fun isNewUser(): Boolean {
        if (isGuest()) return false
        if (!prefs.getBoolean(KEY_IS_NEW_USER, false)) return false
        val since = prefs.getLong(KEY_NEW_USER_SINCE_MS, 0L)
        if (since > 0L && System.currentTimeMillis() - since > NEW_USER_MAX_MS) {
            clearNewUserFlag()
            return false
        }
        return true
    }

    fun clearNewUserFlag() {
        prefs.edit()
            .putBoolean(KEY_IS_NEW_USER, false)
            .remove(KEY_NEW_USER_SINCE_MS)
            .apply()
    }

    fun restoreNewUserFromLegacy(sinceMs: Long) {
        prefs.edit()
            .putBoolean(KEY_IS_NEW_USER, true)
            .putLong(KEY_NEW_USER_SINCE_MS, sinceMs)
            .apply()
    }

    fun logout() {
        prefs.edit()
            .remove(KEY_USER_ID)
            .remove(KEY_EMAIL)
            .putBoolean(KEY_LOGGED_IN, false)
            .putBoolean(KEY_GUEST, false)
            .putBoolean(KEY_IS_NEW_USER, false)
            .remove(KEY_NEW_USER_SINCE_MS)
            .apply()
        _currentUserId.value = null
    }

    fun isRoomMigrationDone(): Boolean = prefs.getBoolean(KEY_MIGRATED_TO_ROOM, false)

    fun setRoomMigrationDone() {
        prefs.edit().putBoolean(KEY_MIGRATED_TO_ROOM, true).apply()
    }

    companion object {
        private const val PREFS_NAME = "session"
        private const val KEY_USER_ID = "current_user_id"
        private const val KEY_EMAIL = "current_email"
        private const val KEY_LOGGED_IN = "is_logged_in"
        private const val KEY_GUEST = "is_guest"
        private const val KEY_IS_NEW_USER = "is_new_user"
        private const val KEY_NEW_USER_SINCE_MS = "new_user_since_ms"
        private const val NEW_USER_MAX_MS = 24L * 60L * 60L * 1000L
        private const val KEY_MIGRATED_TO_ROOM = "migrated_to_room"
    }
}
