package com.example.presenmuh.data.local

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.example.presenmuh.data.model.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

/**
 * Persists JWT Access/Refresh tokens and active user session metadata securely
 * using Android Keystore-backed EncryptedSharedPreferences (FR-04, NFR-09).
 */
class SessionManager(context: Context) {

    private val appContext = context.applicationContext

    private val prefs: SharedPreferences by lazy {
        runCatching { createEncryptedPrefs() }.getOrElse {
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    appContext.deleteSharedPreferences(AppConstants.Prefs.SECURE_PREF_NAME)
                } else {
                    File(
                        appContext.applicationInfo.dataDir,
                        "${AppConstants.Prefs.SHARED_PREFS_DIR}/${AppConstants.Prefs.SECURE_PREF_NAME}${AppConstants.Prefs.XML_EXT}"
                    ).delete()
                }
                createEncryptedPrefs()
            }.getOrElse {
                appContext.getSharedPreferences(
                    "${AppConstants.Prefs.SECURE_PREF_NAME}${AppConstants.Prefs.FALLBACK_SUFFIX}",
                    Context.MODE_PRIVATE
                )
            }
        }
    }

    private fun createEncryptedPrefs(): SharedPreferences {
        val masterKey = MasterKey.Builder(appContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            appContext,
            AppConstants.Prefs.SECURE_PREF_NAME,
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
            .putString(AppConstants.Prefs.KEY_ACCESS_TOKEN, accessToken)
            .putString(AppConstants.Prefs.KEY_REFRESH_TOKEN, refreshToken)
            .putInt(AppConstants.Prefs.KEY_USER_ID, user.id)
            .putString(AppConstants.Prefs.KEY_USERNAME, user.username)
            .putString(AppConstants.Prefs.KEY_NAMA, user.nama)
            .putString(AppConstants.Prefs.KEY_ROLE, user.role)
            .putString(AppConstants.Prefs.KEY_STATUS, user.status)
            .putString(AppConstants.Prefs.KEY_TELEGRAM_ID, user.telegramId)
            .putString(AppConstants.Prefs.KEY_FOTO_URL, user.fotoProfilUrl)
            .putBoolean(AppConstants.Prefs.KEY_PROFILE_COMPLETED, user.isProfileCompleted)
            .apply()
        _isLoggedIn.value = true
    }

    fun updateUserSnapshot(user: UserDto) {
        prefs.edit()
            .putString(AppConstants.Prefs.KEY_NAMA, user.nama)
            .putString(AppConstants.Prefs.KEY_STATUS, user.status)
            .putString(AppConstants.Prefs.KEY_TELEGRAM_ID, user.telegramId)
            .putString(AppConstants.Prefs.KEY_FOTO_URL, user.fotoProfilUrl)
            .putBoolean(AppConstants.Prefs.KEY_PROFILE_COMPLETED, user.isProfileCompleted)
            .apply()
    }

    fun updateTokens(accessToken: String, refreshToken: String) {
        prefs.edit()
            .putString(AppConstants.Prefs.KEY_ACCESS_TOKEN, accessToken)
            .putString(AppConstants.Prefs.KEY_REFRESH_TOKEN, refreshToken)
            .apply()
        _isLoggedIn.value = true
    }

    fun clearSession() {
        val savedBaseUrl = getBaseUrl()
        prefs.edit().clear().putString(AppConstants.Prefs.KEY_BASE_URL, savedBaseUrl).apply()
        _isLoggedIn.value = false
    }

    fun getAccessToken(): String? = prefs.getString(AppConstants.Prefs.KEY_ACCESS_TOKEN, null)
    fun getRefreshToken(): String? = prefs.getString(AppConstants.Prefs.KEY_REFRESH_TOKEN, null)
    fun getUserId(): Int = prefs.getInt(AppConstants.Prefs.KEY_USER_ID, AppConstants.Network.INVALID_USER_ID)
    fun getUsername(): String = prefs.getString(AppConstants.Prefs.KEY_USERNAME, "") ?: ""
    fun getNama(): String = prefs.getString(AppConstants.Prefs.KEY_NAMA, "") ?: ""
    fun getRole(): String = prefs.getString(AppConstants.Prefs.KEY_ROLE, "") ?: ""
    fun getStatus(): String? = prefs.getString(AppConstants.Prefs.KEY_STATUS, null)
    fun getTelegramId(): String? = prefs.getString(AppConstants.Prefs.KEY_TELEGRAM_ID, null)
    fun getFotoUrl(): String? = prefs.getString(AppConstants.Prefs.KEY_FOTO_URL, null)
    fun isProfileCompleted(): Boolean = prefs.getBoolean(AppConstants.Prefs.KEY_PROFILE_COMPLETED, false)

    fun getBaseUrl(): String {
        val raw = prefs.getString(AppConstants.Prefs.KEY_BASE_URL, AppConfig.defaultBaseUrl)?.trim().orEmpty()
        val effective = raw.ifBlank { AppConfig.defaultBaseUrl }
        return if (effective.endsWith(AppConstants.Network.SLASH)) effective else "$effective${AppConstants.Network.SLASH}"
    }

    fun setBaseUrl(url: String) {
        val clean = url.trim().let {
            if (it.endsWith(AppConstants.Network.SLASH)) it else "$it${AppConstants.Network.SLASH}"
        }
        prefs.edit().putString(AppConstants.Prefs.KEY_BASE_URL, clean).apply()
    }

    companion object {
        fun isSupportedRole(role: String?): Boolean =
            role?.trim()?.uppercase() in AppConstants.Roles.SUPPORTED
    }
}
