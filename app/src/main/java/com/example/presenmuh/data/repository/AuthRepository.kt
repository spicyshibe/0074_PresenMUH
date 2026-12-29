package com.example.presenmuh.data.repository

import com.example.presenmuh.R
import com.example.presenmuh.data.local.SessionManager
import com.example.presenmuh.data.model.AuthData
import com.example.presenmuh.data.model.LoginRequest
import com.example.presenmuh.data.model.RefreshTokenRequest
import com.example.presenmuh.data.model.UserDto
import com.example.presenmuh.data.network.ApiService
import com.example.presenmuh.ui.common.UiText

class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {
    suspend fun login(username: String, password: String): ApiResult<AuthData> {
        val result = safeApiCall {
            val resp = apiService.login(LoginRequest(username.trim(), password))
            resp.data ?: throw UiTextException(
                resp.message?.takeIf { it.isNotBlank() }?.let(UiText::DynamicString)
                    ?: UiText.StringResource(R.string.err_login_failed)
            )
        }
        if (result is ApiResult.Success) {
            if (!SessionManager.isSupportedRole(result.data.user.role)) {
                sessionManager.clearSession()
                return ApiResult.Error(
                    UiText.StringResource(R.string.err_role_unsupported_fmt, result.data.user.role)
                )
            }
            sessionManager.saveSession(
                result.data.accessToken,
                result.data.refreshToken,
                result.data.user
            )
        }
        return result
    }

    suspend fun getMe(): ApiResult<UserDto> = safeApiCall {
        val resp = apiService.getMe()
        resp.data ?: throw UiTextException(UiText.StringResource(R.string.err_profile_unavailable))
    }

    suspend fun logout() {
        val refresh = sessionManager.getRefreshToken()
        if (!refresh.isNullOrBlank()) {
            safeApiCall { apiService.logout(RefreshTokenRequest(refresh)) }
        }
        sessionManager.clearSession()
    }
}
