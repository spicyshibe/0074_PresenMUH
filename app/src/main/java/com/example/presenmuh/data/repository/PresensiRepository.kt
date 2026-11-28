package com.example.presenmuh.data.repository

import com.example.presenmuh.data.model.PresensiDto
import com.example.presenmuh.data.model.PresensiPrepareDto
import com.example.presenmuh.data.model.PresensiRequest
import com.example.presenmuh.data.network.ApiService

class PresensiRepository(private val apiService: ApiService) {

    suspend fun preparePresensi(jadwalId: Int): ApiResult<PresensiPrepareDto> = safeApiCall {
        apiService.preparePresensi(jadwalId).data
            ?: throw IllegalStateException("Gagal memuat persiapan presensi.")
    }

    suspend fun listPresensi(jadwalId: Int? = null, query: String? = null): ApiResult<List<PresensiDto>> =
        safeApiCall {
            apiService.listPresensi(
                jadwalId = jadwalId,
                q = query?.takeIf { it.isNotBlank() }
            ).data ?: emptyList()
        }

    suspend fun getPresensiDetail(id: Int): ApiResult<PresensiDto> = safeApiCall {
        apiService.getPresensiById(id).data
            ?: throw IllegalStateException("Detail sesi presensi tidak ditemukan.")
    }

    suspend fun createPresensi(request: PresensiRequest): ApiResult<PresensiDto> = safeApiCall {
        val resp = apiService.createPresensi(request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal menyimpan presensi.")
    }

    suspend fun updatePresensi(id: Int, request: PresensiRequest): ApiResult<PresensiDto> = safeApiCall {
        val resp = apiService.updatePresensi(id, request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal memperbarui presensi.")
    }

    suspend fun deletePresensi(id: Int): ApiResult<Unit> = safeApiCall {
        apiService.deletePresensi(id)
    }
}
