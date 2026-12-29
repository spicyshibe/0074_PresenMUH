package com.example.presenmuh.data.repository

import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.ContentUriHelper
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.data.model.JadwalRequest
import com.example.presenmuh.data.network.ApiService
import com.example.presenmuh.ui.common.UiText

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
        apiService.getJadwalById(id).data
            ?: throw UiTextException(UiText.StringResource(R.string.err_jadwal_not_found))
    }

    suspend fun createJadwal(request: JadwalRequest): ApiResult<JadwalDto> = safeApiCall {
        val resp = apiService.createJadwal(request)
        resp.data ?: throw UiTextException(
            resp.message?.takeIf { it.isNotBlank() }?.let(UiText::DynamicString)
                ?: UiText.StringResource(R.string.err_jadwal_create)
        )
    }

    suspend fun updateJadwal(id: Int, request: JadwalRequest): ApiResult<JadwalDto> = safeApiCall {
        val resp = apiService.updateJadwal(id, request)
        resp.data ?: throw UiTextException(
            resp.message?.takeIf { it.isNotBlank() }?.let(UiText::DynamicString)
                ?: UiText.StringResource(R.string.err_jadwal_update)
        )
    }

    suspend fun deleteJadwal(id: Int): ApiResult<Unit> = safeApiCall {
        apiService.deleteJadwal(id)
    }

    suspend fun importCsv(payload: PickedFilePayload): ApiResult<CsvImportOutcome<JadwalDto>> = safeApiCall {
        val part = ContentUriHelper.toMultipartPart(AppConstants.Network.MEDIA_PART_FILE, payload)
        val resp = apiService.importJadwalCsv(part)
        val msg = resp.message?.takeIf { it.isNotBlank() }?.let(UiText::DynamicString)
            ?: UiText.StringResource(R.string.msg_jadwal_imported_fmt, resp.data.size)
        CsvImportOutcome(
            items = resp.data,
            message = msg
        )
    }
}
