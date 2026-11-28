package com.example.presenmuh.data.repository

import com.example.presenmuh.data.model.UserDto
import com.example.presenmuh.data.model.UserMutationRequest
import com.example.presenmuh.data.network.ApiService

class UserRepository(private val apiService: ApiService) {

    suspend fun listUsers(role: String? = null, query: String? = null): ApiResult<List<UserDto>> =
        safeApiCall {
            apiService.listUsers(role = role, q = query?.takeIf { it.isNotBlank() }).data ?: emptyList()
        }

    suspend fun getUser(id: Int): ApiResult<UserDto> = safeApiCall {
        apiService.getUserById(id).data ?: throw IllegalStateException("Pengguna tidak ditemukan.")
    }

    suspend fun createUser(request: UserMutationRequest): ApiResult<UserDto> = safeApiCall {
        val resp = apiService.createUser(request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal menambahkan akun.")
    }

    suspend fun updateUser(id: Int, request: UserMutationRequest): ApiResult<UserDto> = safeApiCall {
        val resp = apiService.updateUser(id, request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal memperbarui akun.")
    }

    suspend fun deleteUser(id: Int): ApiResult<Unit> = safeApiCall {
        apiService.deleteUser(id)
    }
}
