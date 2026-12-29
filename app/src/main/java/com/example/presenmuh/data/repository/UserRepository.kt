package com.example.presenmuh.data.repository

import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.ContentUriHelper
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.data.model.*
import com.example.presenmuh.data.network.ApiService
import com.example.presenmuh.ui.common.UiText

data class UserCreateOutcome(
    val user: UserDto,
    val generatedCredentials: GeneratedCredentialDto?
)

data class CsvImportOutcome<T>(
    val items: List<T>,
    val message: UiText,
    val credentials: List<GeneratedCredentialDto> = emptyList()
)

class UserRepository(private val apiService: ApiService) {

    suspend fun listUsers(
        role: String? = null,
        status: String? = null,
        query: String? = null
    ): ApiResult<List<UserDto>> = fetchAllPages { page, limit ->
        apiService.listUsers(
            status = status?.takeIf { it.isNotBlank() },
            role = role?.takeIf { it.isNotBlank() },
            q = query?.takeIf { it.isNotBlank() },
            page = page,
            limit = limit
        )
    }

    suspend fun getUser(id: Int): ApiResult<UserDto> = safeApiCall {
        apiService.getUserById(id).data
            ?: throw UiTextException(UiText.StringResource(R.string.err_user_not_found))
    }

    suspend fun createUser(request: UserMutationRequest): ApiResult<UserCreateOutcome> = safeApiCall {
        val resp = apiService.createUser(request)
        val user = resp.data ?: throw UiTextException(
            resp.message?.takeIf { it.isNotBlank() }?.let(UiText::DynamicString)
                ?: UiText.StringResource(R.string.err_user_create)
        )
        UserCreateOutcome(user = user, generatedCredentials = resp.meta?.generatedCredentials)
    }

    suspend fun updateUser(id: Int, request: UserMutationRequest): ApiResult<UserDto> = safeApiCall {
        val resp = apiService.updateUser(id, request)
        resp.data ?: throw UiTextException(
            resp.message?.takeIf { it.isNotBlank() }?.let(UiText::DynamicString)
                ?: UiText.StringResource(R.string.err_user_update)
        )
    }

    suspend fun deleteUser(id: Int): ApiResult<Unit> = safeApiCall {
        apiService.deleteUser(id)
    }

    suspend fun importCsv(payload: PickedFilePayload): ApiResult<CsvImportOutcome<UserDto>> = safeApiCall {
        val part = ContentUriHelper.toMultipartPart(AppConstants.Network.MEDIA_PART_FILE, payload)
        val resp = apiService.importUsersCsv(part)
        val msg = resp.message?.takeIf { it.isNotBlank() }?.let(UiText::DynamicString)
            ?: UiText.StringResource(R.string.msg_users_imported_fmt, resp.data.size)
        CsvImportOutcome(
            items = resp.data,
            message = msg,
            credentials = resp.meta?.generatedCredentials ?: emptyList()
        )
    }
}
