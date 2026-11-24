package com.bombombakery.app.core.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.bombombakery.app.BuildConfig
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

class TokenManager(context: Context) {

    private val prefs: SharedPreferences = createEncryptedPrefs(context)

    private val _sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpired: SharedFlow<Unit> = _sessionExpired

    fun saveSession(token: String, userId: Long, name: String, email: String, role: String) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_NAME, name)
            .putString(KEY_EMAIL, email)
            .putString(KEY_ROLE, role)
            .apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()

    fun getUserName(): String = prefs.getString(KEY_NAME, "Staf") ?: "Staf"

    fun getUserEmail(): String = prefs.getString(KEY_EMAIL, "") ?: ""

    fun getUserRole(): String = prefs.getString(KEY_ROLE, ROLE_ADMIN) ?: ROLE_ADMIN

    fun isSuperadmin(): Boolean = getUserRole() == ROLE_SUPERADMIN

    fun getBaseUrl(): String {
        if (!BuildConfig.DEBUG) return BuildConfig.API_BASE_URL
        val custom = prefs.getString(KEY_DEBUG_URL, null)?.trim()
        return if (custom.isNullOrEmpty()) BuildConfig.API_BASE_URL else ensureTrailingSlash(custom)
    }

    fun setDebugBaseUrl(url: String) {
        if (!BuildConfig.DEBUG) return
        val cleaned = url.trim()
        if (cleaned.isEmpty()) {
            prefs.edit().remove(KEY_DEBUG_URL).apply()
        } else {
            prefs.edit().putString(KEY_DEBUG_URL, ensureTrailingSlash(cleaned)).apply()
        }
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_NAME)
            .remove(KEY_EMAIL)
            .remove(KEY_ROLE)
            .apply()
    }

    fun notifyUnauthorized() {
        clearSession()
        _sessionExpired.tryEmit(Unit)
    }

    private fun ensureTrailingSlash(url: String): String =
        if (url.endsWith("/")) url else "$url/"

    private fun createEncryptedPrefs(context: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    companion object {
        const val ROLE_SUPERADMIN = "superadmin"
        const val ROLE_ADMIN = "admin"

        private const val PREFS_NAME = "bombom_secure_prefs"
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_NAME = "user_name"
        private const val KEY_EMAIL = "user_email"
        private const val KEY_ROLE = "user_role"
        private const val KEY_DEBUG_URL = "debug_base_url"
    }
}
