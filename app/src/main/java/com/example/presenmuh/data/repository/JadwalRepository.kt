package com.example.presenmuh.data.repository

import com.example.presenmuh.data.local.ContentUriHelper
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.data.model.JadwalRequest
import com.example.presenmuh.data.network.ApiService

class JadwalRepository(private val apiService: ApiService) {

    suspend fun listJadwal(query: String? = null, userId: Int? = null): ApiResult<List<JadwalDto>> =
        fetchAllPages { page, limit ->
            apiService.listJadwal(
                q = query?.takeIf { it.isNotBlank() },
                userId = userId,
                page = page,
                limit = limit
            )
        }

    suspend fun getJadwal(id: Int): ApiResult<JadwalDto> = safeApiCall {
        apiService.getJadwalById(id).data ?: throw IllegalStateException("Jadwal tidak ditemukan.")
    }

    suspend fun createJadwal(request: JadwalRequest): ApiResult<JadwalDto> = safeApiCall {
        val resp = apiService.createJadwal(request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal menambahkan jadwal.")
    }

    suspend fun updateJadwal(id: Int, request: JadwalRequest): ApiResult<JadwalDto> = safeApiCall {
        val resp = apiService.updateJadwal(id, request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal memperbarui jadwal.")
    }

    suspend fun deleteJadwal(id: Int): ApiResult<Unit> = safeApiCall {
        apiService.deleteJadwal(id)
    }

    suspend fun importCsv(payload: PickedFilePayload): ApiResult<CsvImportOutcome<JadwalDto>> = safeApiCall {
        val part = ContentUriHelper.toMultipartPart("file", payload)
        val resp = apiService.importJadwalCsv(part)
        CsvImportOutcome(
            items = resp.data,
            message = resp.message ?: "${resp.data.size} jadwal berhasil diimpor."
        )
    }
}
