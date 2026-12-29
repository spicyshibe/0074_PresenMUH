package com.example.presenmuh.data.network

import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.SessionManager
import com.example.presenmuh.data.model.ApiResponse
import com.example.presenmuh.data.model.AuthData
import com.example.presenmuh.data.model.RefreshTokenRequest
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route

/**
 * Coordinates automatic JWT Access Token renewal on HTTP 401 Unauthorized responses
 * with single-retry protection and replay safety (FR-08).
 */
class TokenAuthenticator(
    private val sessionManager: SessionManager,
    private val refreshClient: OkHttpClient = OkHttpClient()
) : Authenticator {

    private val gson = Gson()

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith(AppConstants.Network.LOGIN_PATH_SUFFIX) ||
            path.endsWith(AppConstants.Network.REFRESH_PATH_SUFFIX)
        ) {
            return null
        }

        if (responseCount(response) >= AppConstants.Network.MAX_AUTH_RETRY_COUNT) {
            return null
        }

        val failedToken = response.request.header(AppConstants.Network.HEADER_AUTHORIZATION)
            ?.removePrefix(AppConstants.Network.BEARER_PREFIX)
            ?.trim()

        synchronized(this) {
            val latestToken = sessionManager.getAccessToken()
            // Another concurrent request already refreshed the token
            if (!latestToken.isNullOrBlank() && latestToken != failedToken) {
                return response.request.newBuilder()
                    .header(AppConstants.Network.HEADER_AUTHORIZATION, "${AppConstants.Network.BEARER_PREFIX}$latestToken")
                    .build()
            }

            val refreshToken = sessionManager.getRefreshToken()
            if (refreshToken.isNullOrBlank()) {
                sessionManager.clearSession()
                return null
            }

            val newTokens = executeRefreshSync(refreshToken)
            return if (newTokens != null) {
                sessionManager.updateTokens(newTokens.accessToken, newTokens.refreshToken)
                response.request.newBuilder()
                    .header(AppConstants.Network.HEADER_AUTHORIZATION, "${AppConstants.Network.BEARER_PREFIX}${newTokens.accessToken}")
                    .build()
            } else {
                sessionManager.clearSession()
                null
            }
        }
    }

    private fun executeRefreshSync(refreshToken: String): AuthData? {
        return try {
            val url = "${sessionManager.getBaseUrl()}${AppConstants.Network.REFRESH_CALL_PATH}"
            val jsonBody = gson.toJson(RefreshTokenRequest(refreshToken))
                .toRequestBody(AppConstants.Network.CONTENT_TYPE_JSON.toMediaType())
            val req = Request.Builder()
                .url(url)
                .post(jsonBody)
                .build()

            refreshClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val bodyStr = resp.body?.string() ?: return null
                val type = object : TypeToken<ApiResponse<AuthData>>() {}.type
                val parsed: ApiResponse<AuthData> = gson.fromJson(bodyStr, type)
                if (parsed.success) parsed.data else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
