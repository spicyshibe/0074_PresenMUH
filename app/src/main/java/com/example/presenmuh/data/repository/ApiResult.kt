package com.example.presenmuh.data.repository

import com.example.presenmuh.data.model.ApiResponse
import com.example.presenmuh.data.model.ErrorEnvelope
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T, val message: String? = null) : ApiResult<T>()
    data class Error(val message: String, val code: String? = null) : ApiResult<Nothing>()
}

private val errorGson = Gson()

/**
 * Shared safe API call wrapper converting Retrofit/OkHttp exceptions into clean Indonesian
 * messages without crashing the Compose UI (NFR-18).
 */
suspend fun <T> safeApiCall(call: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(call())
    } catch (e: HttpException) {
        val rawBody = e.response()?.errorBody()?.string()
        val parsed = try {
            if (!rawBody.isNullOrBlank()) errorGson.fromJson(rawBody, ErrorEnvelope::class.java) else null
        } catch (_: Exception) {
            null
        }
        val msg = parsed?.message ?: when (e.code()) {
            401 -> "Sesi berakhir atau kredensial salah. Silakan login kembali."
            403 -> "Anda tidak memiliki izin mengakses fitur ini."
            404 -> "Data tidak ditemukan."
            409 -> "Data duplikat atau masih terhubung dengan data lain."
            else -> "Gagal terhubung ke server (HTTP ${e.code()})."
        }
        ApiResult.Error(message = msg, code = parsed?.code)
    } catch (_: IOException) {
        ApiResult.Error("Tidak dapat terhubung ke server. Periksa koneksi jaringan atau Base URL.")
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Terjadi kesalahan yang tidak diketahui.")
    }
}

/**
 * Aggregates all paginated backend pages cleanly so list screens never silently
 * truncate past page 1 as campus data grows across semesters.
 */
suspend fun <T> fetchAllPages(
    pageSize: Int = 100,
    maxPages: Int = 50,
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
