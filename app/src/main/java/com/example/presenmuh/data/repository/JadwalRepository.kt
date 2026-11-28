package com.example.presenmuh.data.repository

import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.data.model.JadwalRequest
import com.example.presenmuh.data.network.ApiService

class JadwalRepository(private val apiService: ApiService) {

    suspend fun listJadwal(query: String? = null, asistenId: Int? = null): ApiResult<List<JadwalDto>> =
        safeApiCall {
            apiService.listJadwal(q = query?.takeIf { it.isNotBlank() }, asistenId = asistenId).data
                ?: emptyList()
        }

    suspend fun getJadwal(id: Int): ApiResult<JadwalDto> = safeApiCall {
        apiService.getJadwalById(id).data ?: throw IllegalStateException("Jadwal tidak ditemukan.")
    }

    suspend fun createJadwal(request: JadwalRequest): ApiResult<JadwalDto> = safeApiCall {
        val resp = apiService.createJadwal(request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal menyimpan jadwal.")
    }

    suspend fun updateJadwal(id: Int, request: JadwalRequest): ApiResult<JadwalDto> = safeApiCall {
        val resp = apiService.updateJadwal(id, request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal memperbarui jadwal.")
    }

    suspend fun deleteJadwal(id: Int): ApiResult<Unit> = safeApiCall {
        apiService.deleteJadwal(id)
    }
}
