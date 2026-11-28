package com.example.presenmuh.data.model

import com.google.gson.annotations.SerializedName

data class UserDto(
    val id: Int = 0,
    val username: String = "",
    val nama: String = "",
    val role: String = "",
    @SerializedName("nomor_induk") val nomorInduk: String = "",
    val email: String = "",
    @SerializedName("no_hp") val noHp: String = "",
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val password: String,
    val nama: String,
    val role: String,
    @SerializedName("nomor_induk") val nomorInduk: String,
    val email: String,
    @SerializedName("no_hp") val noHp: String,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null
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
    val username: String? = null,
    val password: String? = null,
    val nama: String,
    val role: String? = null,
    @SerializedName("nomor_induk") val nomorInduk: String,
    val email: String,
    @SerializedName("no_hp") val noHp: String,
    @SerializedName("dynamic_fields") val dynamicFields: Map<String, String>? = null
)
