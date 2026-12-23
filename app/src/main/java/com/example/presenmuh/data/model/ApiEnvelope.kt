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

data class UserCreateResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: UserDto? = null,
    val meta: UserCreateMeta? = null
)

data class UserCreateMeta(
    @SerializedName("generated_credentials") val generatedCredentials: GeneratedCredentialDto? = null
)

data class CsvImportResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<T> = emptyList(),
    val meta: CsvImportMeta? = null
)

data class CsvImportMeta(
    val count: Int = 0,
    @SerializedName("generated_credentials") val generatedCredentials: List<GeneratedCredentialDto>? = null
)

data class ProfileUpdateResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: UserDto? = null,
    val meta: ProfileStorageMeta? = null
)

data class ProfileStorageMeta(
    @SerializedName("storage_mode") val storageMode: String? = null
)

data class RekapGajiResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<RekapGajiRowDto> = emptyList(),
    val meta: RekapGajiMetaDto? = null
)

data class ErrorEnvelope(
    val success: Boolean = false,
    val code: String? = null,
    val message: String? = null
)
