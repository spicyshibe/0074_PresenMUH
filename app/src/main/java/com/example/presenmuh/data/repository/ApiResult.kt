package com.example.presenmuh.data.repository

import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.model.ApiResponse
import com.example.presenmuh.data.model.ErrorEnvelope
import com.example.presenmuh.ui.common.UiText
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T, val message: String? = null) : ApiResult<T>()
    data class Error(val message: UiText, val code: String? = null) : ApiResult<Nothing>()
}

class UiTextException(val uiText: UiText) : IllegalStateException()

private val errorGson = Gson()

/**
 * Shared safe API call wrapper converting Retrofit/OkHttp exceptions into localized
 * [UiText] messages without crashing the Compose UI (NFR-18).
 */
suspend fun <T> safeApiCall(call: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(call())
    } catch (e: UiTextException) {
        ApiResult.Error(e.uiText)
    } catch (e: HttpException) {
        val rawBody = e.response()?.errorBody()?.string()
        val parsed = try {
            if (!rawBody.isNullOrBlank()) errorGson.fromJson(rawBody, ErrorEnvelope::class.java) else null
        } catch (_: Exception) {
            null
        }
        val uiText = parsed?.message?.takeIf { it.isNotBlank() }?.let(UiText::DynamicString)
            ?: when (e.code()) {
                AppConstants.HttpCodes.UNAUTHORIZED -> UiText.StringResource(R.string.err_http_401)
                AppConstants.HttpCodes.FORBIDDEN -> UiText.StringResource(R.string.err_http_403)
                AppConstants.HttpCodes.NOT_FOUND -> UiText.StringResource(R.string.err_http_404)
                AppConstants.HttpCodes.CONFLICT -> UiText.StringResource(R.string.err_http_409)
                else -> UiText.StringResource(R.string.err_http_generic_fmt, e.code())
            }
        ApiResult.Error(message = uiText, code = parsed?.code)
    } catch (_: IOException) {
        ApiResult.Error(UiText.StringResource(R.string.err_network_io))
    } catch (e: Exception) {
        val uiText = e.message?.takeIf { it.isNotBlank() }?.let(UiText::DynamicString)
            ?: UiText.StringResource(R.string.err_unknown)
        ApiResult.Error(uiText)
    }
}

/**
 * Aggregates all paginated backend pages cleanly so list screens never silently
 * truncate past page 1 as campus data grows across semesters.
 */
suspend fun <T> fetchAllPages(
    pageSize: Int = AppConstants.Bounds.DEFAULT_PAGE_SIZE,
    maxPages: Int = AppConstants.Bounds.MAX_PAGES,
    fetchPage: suspend (page: Int, limit: Int) -> ApiResponse<List<T>>
): ApiResult<List<T>> = safeApiCall {
    val allItems = mutableListOf<T>()
    for (page in 1..maxPages) {
        val resp = fetchPage(page, pageSize)
        val chunk = resp.data ?: emptyList()
        allItems.addAll(chunk)
        val metaTotal = resp.meta?.total
        val reachedEnd = chunk.isEmpty() ||
            (metaTotal != null && allItems.size >= metaTotal) ||
            (metaTotal == null && chunk.size < pageSize)
        if (reachedEnd) break
    }
    allItems
}
