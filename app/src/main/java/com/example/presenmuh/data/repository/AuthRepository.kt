package com.example.presenmuh.data.repository

import com.example.presenmuh.data.local.SessionManager
import com.example.presenmuh.data.model.AuthData
import com.example.presenmuh.data.model.LoginRequest
import com.example.presenmuh.data.model.RefreshTokenRequest
import com.example.presenmuh.data.model.RegisterRequest
import com.example.presenmuh.data.model.UserDto
import com.example.presenmuh.data.network.ApiService

class AuthRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {
    suspend fun login(username: String, password: String): ApiResult<AuthData> {
        val result = safeApiCall {
            val resp = apiService.login(LoginRequest(username.trim(), password))
            resp.data ?: throw IllegalStateException(resp.message ?: "Login gagal.")
        }
        if (result is ApiResult.Success) {
            sessionManager.saveSession(
                result.data.accessToken,
                result.data.refreshToken,
                result.data.user
            )
        }
        return result
    }

    suspend fun register(request: RegisterRequest): ApiResult<AuthData> {
        val result = safeApiCall {
            val resp = apiService.register(request)
            resp.data ?: throw IllegalStateException(resp.message ?: "Registrasi gagal.")
        }
        if (result is ApiResult.Success) {
            sessionManager.saveSession(
                result.data.accessToken,
                result.data.refreshToken,
                result.data.user
            )
        }
        return result
    }

    suspend fun getProfile(): ApiResult<UserDto> = safeApiCall {
        val resp = apiService.getMe()
        resp.data ?: throw IllegalStateException("Profil pengguna tidak tersedia.")
    }

    suspend fun logout() {
        val refresh = sessionManager.getRefreshToken()
        if (!refresh.isNullOrBlank()) {
            safeApiCall { apiService.logout(RefreshTokenRequest(refresh)) }
        }
        sessionManager.clearSession()
    }
}
