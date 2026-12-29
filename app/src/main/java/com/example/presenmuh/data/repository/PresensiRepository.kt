package com.example.presenmuh.data.repository

import com.example.presenmuh.R
import com.example.presenmuh.data.model.PresensiDto
import com.example.presenmuh.data.model.PresensiRequest
import com.example.presenmuh.data.network.ApiService
import com.example.presenmuh.ui.common.UiText

class PresensiRepository(private val apiService: ApiService) {

    suspend fun listPresensi(jadwalId: Int? = null, query: String? = null): ApiResult<List<PresensiDto>> =
        fetchAllPages { page, limit ->
            apiService.listPresensi(
                jadwalId = jadwalId,
                q = query?.takeIf { it.isNotBlank() },
                page = page,
                limit = limit
            )
        }

    suspend fun getPresensi(id: Int): ApiResult<PresensiDto> = safeApiCall {
        apiService.getPresensiById(id).data
            ?: throw UiTextException(UiText.StringResource(R.string.err_presensi_not_found))
    }

    suspend fun createPresensi(request: PresensiRequest): ApiResult<PresensiDto> = safeApiCall {
        val resp = apiService.createPresensi(request)
        resp.data ?: throw UiTextException(
            resp.message?.takeIf { it.isNotBlank() }?.let(UiText::DynamicString)
                ?: UiText.StringResource(R.string.err_presensi_create)
        )
    }

    suspend fun updatePresensi(id: Int, request: PresensiRequest): ApiResult<PresensiDto> = safeApiCall {
        val resp = apiService.updatePresensi(id, request)
        resp.data ?: throw UiTextException(
            resp.message?.takeIf { it.isNotBlank() }?.let(UiText::DynamicString)
                ?: UiText.StringResource(R.string.err_presensi_update)
        )
    }

    suspend fun deletePresensi(id: Int): ApiResult<Unit> = safeApiCall {
        apiService.deletePresensi(id)
    }
}
