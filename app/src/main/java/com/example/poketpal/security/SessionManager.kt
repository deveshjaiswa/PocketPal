package com.example.poketpal.security

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    private val secureStorage: SecureStorage
) {
    private val LAST_ACTIVITY_KEY = "last_activity_timestamp"
    private val SESSION_TIMEOUT = 5 * 60 * 1000L // 5 minutes

    fun updateActivity() {
        secureStorage.saveString(LAST_ACTIVITY_KEY, System.currentTimeMillis().toString())
    }

    fun isSessionValid(): Boolean {
        val lastActivity = secureStorage.getString(LAST_ACTIVITY_KEY)?.toLongOrNull() ?: 0L
        val currentTime = System.currentTimeMillis()
        return (currentTime - lastActivity) < SESSION_TIMEOUT
    }

    fun logout() {
        secureStorage.clear()
    }
}
