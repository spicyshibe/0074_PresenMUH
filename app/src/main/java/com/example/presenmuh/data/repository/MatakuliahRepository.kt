package com.example.presenmuh.data.repository

import com.example.presenmuh.data.local.ContentUriHelper
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.data.model.MatakuliahDto
import com.example.presenmuh.data.model.MatakuliahRequest
import com.example.presenmuh.data.network.ApiService

class MatakuliahRepository(private val apiService: ApiService) {

    suspend fun listMatakuliah(query: String? = null): ApiResult<List<MatakuliahDto>> = fetchAllPages { page, limit ->
        apiService.listMatakuliah(
            q = query?.takeIf { it.isNotBlank() },
            page = page,
            limit = limit
        )
    }

    suspend fun getMatakuliah(id: Int): ApiResult<MatakuliahDto> = safeApiCall {
        apiService.getMatakuliahById(id).data ?: throw IllegalStateException("Data matakuliah tidak ditemukan.")
    }

    suspend fun createMatakuliah(request: MatakuliahRequest): ApiResult<MatakuliahDto> = safeApiCall {
        val resp = apiService.createMatakuliah(request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal menambah matakuliah.")
    }

    suspend fun updateMatakuliah(id: Int, request: MatakuliahRequest): ApiResult<MatakuliahDto> = safeApiCall {
        val resp = apiService.updateMatakuliah(id, request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal memperbarui matakuliah.")
    }

    suspend fun deleteMatakuliah(id: Int): ApiResult<Unit> = safeApiCall {
        apiService.deleteMatakuliah(id)
    }

    suspend fun importCsv(payload: PickedFilePayload): ApiResult<CsvImportOutcome<MatakuliahDto>> = safeApiCall {
        val part = ContentUriHelper.toMultipartPart("file", payload)
        val resp = apiService.importMatakuliahCsv(part)
        CsvImportOutcome(
            items = resp.data,
            message = resp.message ?: "${resp.data.size} matakuliah berhasil diimpor."
        )
    }
}
