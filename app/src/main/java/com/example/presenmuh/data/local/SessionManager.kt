package com.example.presenmuh.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.presenmuh.BuildConfig
import com.example.presenmuh.data.model.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists JWT Access/Refresh tokens and active user session metadata securely
 * using Android Keystore-backed EncryptedSharedPreferences (FR-04, NFR-09).
 */
class SessionManager(context: Context) {

    private val appContext = context.applicationContext

    private val prefs: SharedPreferences by lazy {
        runCatching { createEncryptedPrefs() }.getOrElse {
            runCatching {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                    appContext.deleteSharedPreferences(PREF_NAME)
                } else {
                    java.io.File(appContext.applicationInfo.dataDir, "shared_prefs/$PREF_NAME.xml").delete()
                }
                createEncryptedPrefs()
            }.getOrElse {
                appContext.getSharedPreferences("${PREF_NAME}_fallback", Context.MODE_PRIVATE)
            }
        }
    }

    private fun createEncryptedPrefs(): SharedPreferences {
        val masterKey = MasterKey.Builder(appContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            appContext,
            PREF_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    init {
        val hasTokens = !getAccessToken().isNullOrBlank() && !getRefreshToken().isNullOrBlank()
        if (hasTokens && isSupportedRole(getRole())) {
            _isLoggedIn.value = true
        } else {
            if (hasTokens || getRole().isNotBlank()) {
                clearSession()
            }
            _isLoggedIn.value = false
        }
    }

    fun saveSession(accessToken: String, refreshToken: String, user: UserDto) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putInt(KEY_USER_ID, user.id)
            .putString(KEY_USERNAME, user.username)
            .putString(KEY_NAMA, user.nama)
            .putString(KEY_ROLE, user.role)
            .putString(KEY_STATUS, user.status)
            .putString(KEY_TELEGRAM_ID, user.telegramId)
            .putString(KEY_FOTO_URL, user.fotoProfilUrl)
            .putBoolean(KEY_PROFILE_COMPLETED, user.isProfileCompleted)
            .apply()
        _isLoggedIn.value = true
    }

    fun updateUserSnapshot(user: UserDto) {
        prefs.edit()
            .putString(KEY_NAMA, user.nama)
            .putString(KEY_STATUS, user.status)
            .putString(KEY_TELEGRAM_ID, user.telegramId)
            .putString(KEY_FOTO_URL, user.fotoProfilUrl)
            .putBoolean(KEY_PROFILE_COMPLETED, user.isProfileCompleted)
            .apply()
    }

    fun updateTokens(accessToken: String, refreshToken: String) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .apply()
        _isLoggedIn.value = true
    }

    fun clearSession() {
        val savedBaseUrl = getBaseUrl()
        prefs.edit().clear().putString(KEY_BASE_URL, savedBaseUrl).apply()
        _isLoggedIn.value = false
    }

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)
    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)
    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)
    fun getUsername(): String = prefs.getString(KEY_USERNAME, "") ?: ""
    fun getNama(): String = prefs.getString(KEY_NAMA, "") ?: ""
    fun getRole(): String = prefs.getString(KEY_ROLE, "") ?: ""
    fun getStatus(): String? = prefs.getString(KEY_STATUS, null)
    fun getTelegramId(): String? = prefs.getString(KEY_TELEGRAM_ID, null)
    fun getFotoUrl(): String? = prefs.getString(KEY_FOTO_URL, null)
    fun isProfileCompleted(): Boolean = prefs.getBoolean(KEY_PROFILE_COMPLETED, false)

    fun getBaseUrl(): String {
        val raw = prefs.getString(KEY_BASE_URL, BuildConfig.BASE_URL)?.trim().orEmpty()
        val effective = raw.ifBlank { BuildConfig.BASE_URL }
        return if (effective.endsWith("/")) effective else "$effective/"
    }

    fun setBaseUrl(url: String) {
        val clean = url.trim().let { if (it.endsWith("/")) it else "$it/" }
        prefs.edit().putString(KEY_BASE_URL, clean).apply()
    }

    companion object {
        private const val PREF_NAME = "presenmuh_secure_session"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_NAMA = "nama"
        private const val KEY_ROLE = "role"
        private const val KEY_STATUS = "status"
        private const val KEY_TELEGRAM_ID = "telegram_id"
        private const val KEY_FOTO_URL = "foto_profil_url"
        private const val KEY_PROFILE_COMPLETED = "is_profile_completed"
        private const val KEY_BASE_URL = "base_url"

        private val SUPPORTED_ROLES = setOf("ADMIN", "ASDOS_INSTRUKTUR")

        fun isSupportedRole(role: String?): Boolean =
            role?.trim()?.uppercase() in SUPPORTED_ROLES
    }
}
