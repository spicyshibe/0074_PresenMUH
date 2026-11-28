package com.example.presenmuh.data.repository

import com.example.presenmuh.data.model.MateriDto
import com.example.presenmuh.data.model.MateriRequest
import com.example.presenmuh.data.network.ApiService

class MateriRepository(private val apiService: ApiService) {

    suspend fun listMateri(jadwalId: Int? = null, query: String? = null): ApiResult<List<MateriDto>> =
        safeApiCall {
            apiService.listMateri(
                jadwalId = jadwalId,
                q = query?.takeIf { it.isNotBlank() }
            ).data ?: emptyList()
        }

    suspend fun getMateri(id: Int): ApiResult<MateriDto> = safeApiCall {
        apiService.getMateriById(id).data ?: throw IllegalStateException("Materi tidak ditemukan.")
    }

    suspend fun createMateri(request: MateriRequest): ApiResult<MateriDto> = safeApiCall {
        val resp = apiService.createMateri(request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal menyimpan materi.")
    }

    suspend fun updateMateri(id: Int, request: MateriRequest): ApiResult<MateriDto> = safeApiCall {
        val resp = apiService.updateMateri(id, request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal memperbarui materi.")
    }

    suspend fun deleteMateri(id: Int): ApiResult<Unit> = safeApiCall {
        apiService.deleteMateri(id)
    }
}
