package com.example.presenmuh.data.repository

import com.example.presenmuh.data.local.ContentUriHelper
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.data.model.*
import com.example.presenmuh.data.network.ApiService

data class UserCreateOutcome(
    val user: UserDto,
    val generatedCredentials: GeneratedCredentialDto?
)

data class CsvImportOutcome<T>(
    val items: List<T>,
    val message: String,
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
        apiService.getUserById(id).data ?: throw IllegalStateException("Pengguna tidak ditemukan.")
    }

    suspend fun createUser(request: UserMutationRequest): ApiResult<UserCreateOutcome> = safeApiCall {
        val resp = apiService.createUser(request)
        val user = resp.data ?: throw IllegalStateException(resp.message ?: "Gagal menambahkan pengguna.")
        UserCreateOutcome(user = user, generatedCredentials = resp.meta?.generatedCredentials)
    }

    suspend fun updateUser(id: Int, request: UserMutationRequest): ApiResult<UserDto> = safeApiCall {
        val resp = apiService.updateUser(id, request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal memperbarui pengguna.")
    }

    suspend fun deleteUser(id: Int): ApiResult<Unit> = safeApiCall {
        apiService.deleteUser(id)
    }

    suspend fun importCsv(payload: PickedFilePayload): ApiResult<CsvImportOutcome<UserDto>> = safeApiCall {
        val part = ContentUriHelper.toMultipartPart("file", payload)
        val resp = apiService.importUsersCsv(part)
        CsvImportOutcome(
            items = resp.data,
            message = resp.message ?: "${resp.data.size} pengguna berhasil diimpor.",
            credentials = resp.meta?.generatedCredentials ?: emptyList()
        )
    }
}
