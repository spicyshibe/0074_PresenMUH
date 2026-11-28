package com.example.presenmuh.data.network

import com.example.presenmuh.data.local.SessionManager
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Dynamically applies configured Server Base URL and attaches the Bearer JWT Access Token
 * to protected API endpoints (FR-01, FR-07).
 */
class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val builder = original.newBuilder()

        // Allow runtime server URL switching for USB / LAN / Vercel debugging
        val configuredBase = sessionManager.getBaseUrl().toHttpUrlOrNull()
        if (configuredBase != null) {
            val basePrefix = configuredBase.encodedPath.trimEnd('/')
            val originalPath = original.url.encodedPath
            val mergedPath = if (basePrefix.isNotEmpty() && !originalPath.startsWith(basePrefix)) {
                "$basePrefix$originalPath"
            } else {
                originalPath
            }
            val newUrl = original.url.newBuilder()
                .scheme(configuredBase.scheme)
                .host(configuredBase.host)
                .port(configuredBase.port)
                .encodedPath(mergedPath)
                .build()
            builder.url(newUrl)
        }

        val path = original.url.encodedPath
        val isPublicAuth = path.endsWith("/api/auth/login") ||
            path.endsWith("/api/auth/register") ||
            path.endsWith("/api/auth/refresh-token")

        if (!isPublicAuth) {
            val token = sessionManager.getAccessToken()
            if (!token.isNullOrBlank()) {
                builder.header("Authorization", "Bearer $token")
            }
        }

        return chain.proceed(builder.build())
    }
}
