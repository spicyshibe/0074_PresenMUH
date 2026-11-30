package com.example.presenmuh.data.repository

import com.example.presenmuh.data.model.PresensiDto
import com.example.presenmuh.data.model.PresensiRequest
import com.example.presenmuh.data.network.ApiService

class PresensiRepository(private val apiService: ApiService) {

    suspend fun listPresensi(jadwalId: Int? = null, query: String? = null): ApiResult<List<PresensiDto>> =
        safeApiCall {
            apiService.listPresensi(
                jadwalId = jadwalId,
                q = query?.takeIf { it.isNotBlank() }
            ).data ?: emptyList()
        }

    suspend fun getPresensiDetail(id: Int): ApiResult<PresensiDto> = safeApiCall {
        apiService.getPresensiById(id).data
            ?: throw IllegalStateException("Detail presensi asisten tidak ditemukan.")
    }

    suspend fun updatePresensi(id: Int, request: PresensiRequest): ApiResult<PresensiDto> = safeApiCall {
        val resp = apiService.updatePresensi(id, request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal memperbarui presensi.")
    }

    suspend fun resetPresensi(id: Int): ApiResult<Unit> = safeApiCall {
        apiService.deletePresensi(id)
    }
}
