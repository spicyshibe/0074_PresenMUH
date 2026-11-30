package com.example.presenmuh.data.repository

import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.data.model.JadwalPertemuanDto
import com.example.presenmuh.data.model.JadwalPertemuanMutationRequest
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

    suspend fun listPertemuanJadwal(jadwalId: Int, query: String? = null): ApiResult<List<JadwalPertemuanDto>> =
        safeApiCall {
            apiService.listPertemuanJadwal(
                jadwalId = jadwalId,
                q = query?.takeIf { it.isNotBlank() }
            ).data ?: emptyList()
        }

    suspend fun createPertemuanJadwal(
        jadwalId: Int,
        request: JadwalPertemuanMutationRequest
    ): ApiResult<JadwalPertemuanDto> = safeApiCall {
        val resp = apiService.createPertemuanJadwal(jadwalId, request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal menambahkan pertemuan.")
    }

    suspend fun updatePertemuanJadwal(
        jadwalId: Int,
        pertemuanId: Int,
        request: JadwalPertemuanMutationRequest
    ): ApiResult<JadwalPertemuanDto> = safeApiCall {
        val resp = apiService.updatePertemuanJadwal(jadwalId, pertemuanId, request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal memperbarui jadwal pertemuan.")
    }

    suspend fun deletePertemuanJadwal(jadwalId: Int, pertemuanId: Int): ApiResult<Unit> = safeApiCall {
        apiService.deletePertemuanJadwal(jadwalId, pertemuanId)
    }
}
