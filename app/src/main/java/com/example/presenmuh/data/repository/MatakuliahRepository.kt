package com.example.presenmuh.data.repository

import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.ContentUriHelper
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.data.model.MatakuliahDto
import com.example.presenmuh.data.model.MatakuliahRequest
import com.example.presenmuh.data.network.ApiService
import com.example.presenmuh.ui.common.UiText

class MatakuliahRepository(private val apiService: ApiService) {

    suspend fun listMatakuliah(query: String? = null): ApiResult<List<MatakuliahDto>> = fetchAllPages { page, limit ->
        apiService.listMatakuliah(
            q = query?.takeIf { it.isNotBlank() },
            page = page,
            limit = limit
        )
    }

    suspend fun getMatakuliah(id: Int): ApiResult<MatakuliahDto> = safeApiCall {
        apiService.getMatakuliahById(id).data
            ?: throw UiTextException(UiText.StringResource(R.string.err_matakuliah_not_found))
    }

    suspend fun createMatakuliah(request: MatakuliahRequest): ApiResult<MatakuliahDto> = safeApiCall {
        val resp = apiService.createMatakuliah(request)
        resp.data ?: throw UiTextException(
            resp.message?.takeIf { it.isNotBlank() }?.let(UiText::DynamicString)
                ?: UiText.StringResource(R.string.err_matakuliah_create)
        )
    }

    suspend fun updateMatakuliah(id: Int, request: MatakuliahRequest): ApiResult<MatakuliahDto> = safeApiCall {
        val resp = apiService.updateMatakuliah(id, request)
        resp.data ?: throw UiTextException(
            resp.message?.takeIf { it.isNotBlank() }?.let(UiText::DynamicString)
                ?: UiText.StringResource(R.string.err_matakuliah_update)
        )
    }

    suspend fun deleteMatakuliah(id: Int): ApiResult<Unit> = safeApiCall {
        apiService.deleteMatakuliah(id)
    }

    suspend fun importCsv(payload: PickedFilePayload): ApiResult<CsvImportOutcome<MatakuliahDto>> = safeApiCall {
        val part = ContentUriHelper.toMultipartPart(AppConstants.Network.MEDIA_PART_FILE, payload)
        val resp = apiService.importMatakuliahCsv(part)
        val msg = resp.message?.takeIf { it.isNotBlank() }?.let(UiText::DynamicString)
            ?: UiText.StringResource(R.string.msg_matakuliah_imported_fmt, resp.data.size)
        CsvImportOutcome(
            items = resp.data,
            message = msg
        )
    }
}
