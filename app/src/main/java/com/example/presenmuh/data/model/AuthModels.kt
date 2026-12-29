package com.example.presenmuh.data.model

import com.example.presenmuh.data.local.AppConstants
import com.google.gson.annotations.SerializedName

data class UserScheduleSummaryDto(
    val id: Int = 0,
    val matakuliah: String = "",
    val hari: String = "",
    @SerializedName("jam_masuk") val jamMasuk: String = "",
    @SerializedName("jam_keluar") val jamKeluar: String = "",
    val kelas: String? = null,
    val ruangan: String = "",
    @SerializedName("peran_di_kelas") val peranDiKelas: String? = null,
    val label: String = ""
)

data class UserDto(
    val id: Int = 0,
    val username: String = "",
    val nama: String = "",
    val role: String = "",
    val status: String? = null,
    @SerializedName("telegram_id") val telegramId: String? = null,
    @SerializedName("foto_profil_url") val fotoProfilUrl: String? = null,
    @SerializedName("is_profile_completed") val isProfileCompleted: Boolean = false,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null,
    @SerializedName("jadwal_ids") val jadwalIds: List<Int> = emptyList(),
    @SerializedName("jadwal_list") val jadwalList: List<UserScheduleSummaryDto> = emptyList()
)

data class GeneratedCredentialDto(
    val nama: String = "",
    val status: String = "",
    val username: String = "",
    @SerializedName("temporary_password") val temporaryPassword: String = ""
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class RefreshTokenRequest(
    val refreshToken: String
)

data class AuthData(
    val user: UserDto,
    val accessToken: String,
    val refreshToken: String
)

data class UserMutationRequest(
    val nama: String,
    val status: String = AppConstants.TeacherStatus.ASISTEN,
    @SerializedName("jadwal_ids") val jadwalIds: List<Int> = emptyList(),
    val username: String? = null,
    val password: String? = null,
    @SerializedName("telegram_id") val telegramId: String? = null,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null
)
