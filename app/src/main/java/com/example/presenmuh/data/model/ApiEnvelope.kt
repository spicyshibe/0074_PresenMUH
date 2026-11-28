package com.example.presenmuh.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val code: String? = null,
    val data: T? = null,
    val meta: PaginationMeta? = null
)

data class PaginationMeta(
    val page: Int = 1,
    val limit: Int = 50,
    val total: Int = 0
)

data class ErrorEnvelope(
    val success: Boolean = false,
    val code: String? = null,
    val message: String? = null
)
