package com.example.presenmuh.data.network

import com.example.presenmuh.data.model.*
import retrofit2.http.*

interface ApiService {

    // === Auth ===
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<AuthData>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<AuthData>

    @POST("api/auth/refresh-token")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): ApiResponse<AuthData>

    @POST("api/auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest): ApiResponse<Any>

    @GET("api/auth/me")
    suspend fun getMe(): ApiResponse<UserDto>

    // === Users / Asisten CRUDS (Admin) ===
    @GET("api/users")
    suspend fun listUsers(
        @Query("role") role: String? = null,
        @Query("q") q: String? = null
    ): ApiResponse<List<UserDto>>

    @GET("api/users/{id}")
    suspend fun getUserById(@Path("id") id: Int): ApiResponse<UserDto>

    @POST("api/users")
    suspend fun createUser(@Body request: UserMutationRequest): ApiResponse<UserDto>

    @PUT("api/users/{id}")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body request: UserMutationRequest
    ): ApiResponse<UserDto>

    @DELETE("api/users/{id}")
    suspend fun deleteUser(@Path("id") id: Int): ApiResponse<Any>

    // === Jadwal CRUDS ===
    @GET("api/jadwal")
    suspend fun listJadwal(
        @Query("q") q: String? = null,
        @Query("asistenId") asistenId: Int? = null
    ): ApiResponse<List<JadwalDto>>

    @GET("api/jadwal/{id}")
    suspend fun getJadwalById(@Path("id") id: Int): ApiResponse<JadwalDto>

    @POST("api/jadwal")
    suspend fun createJadwal(@Body request: JadwalRequest): ApiResponse<JadwalDto>

    @PUT("api/jadwal/{id}")
    suspend fun updateJadwal(
        @Path("id") id: Int,
        @Body request: JadwalRequest
    ): ApiResponse<JadwalDto>

    @DELETE("api/jadwal/{id}")
    suspend fun deleteJadwal(@Path("id") id: Int): ApiResponse<Any>

    @GET("api/jadwal/{jadwalId}/pertemuan")
    suspend fun listPertemuanJadwal(
        @Path("jadwalId") jadwalId: Int,
        @Query("q") q: String? = null
    ): ApiResponse<List<JadwalPertemuanDto>>

    @PUT("api/jadwal/{jadwalId}/pertemuan/{pertemuanId}")
    suspend fun updatePertemuanJadwal(
        @Path("jadwalId") jadwalId: Int,
        @Path("pertemuanId") pertemuanId: Int,
        @Body request: JadwalPertemuanUpdateRequest
    ): ApiResponse<JadwalPertemuanDto>

    // === Materi 1..8 CRUDS ===
    @GET("api/materi")
    suspend fun listMateri(
        @Query("jadwalId") jadwalId: Int? = null,
        @Query("q") q: String? = null
    ): ApiResponse<List<MateriDto>>

    @GET("api/materi/{id}")
    suspend fun getMateriById(@Path("id") id: Int): ApiResponse<MateriDto>

    @POST("api/materi")
    suspend fun createMateri(@Body request: MateriRequest): ApiResponse<MateriDto>

    @PUT("api/materi/{id}")
    suspend fun updateMateri(
        @Path("id") id: Int,
        @Body request: MateriRequest
    ): ApiResponse<MateriDto>

    @DELETE("api/materi/{id}")
    suspend fun deleteMateri(@Path("id") id: Int): ApiResponse<Any>

    // === Presensi Kehadiran Asisten CRUDS ===
    @GET("api/presensi/prepare/{jadwalId}")
    suspend fun preparePresensi(@Path("jadwalId") jadwalId: Int): ApiResponse<PresensiPrepareDto>

    @GET("api/presensi")
    suspend fun listPresensi(
        @Query("jadwalId") jadwalId: Int? = null,
        @Query("q") q: String? = null
    ): ApiResponse<List<PresensiDto>>

    @GET("api/presensi/{id}")
    suspend fun getPresensiById(@Path("id") id: Int): ApiResponse<PresensiDto>

    @POST("api/presensi")
    suspend fun createPresensi(@Body request: PresensiRequest): ApiResponse<PresensiDto>

    @PUT("api/presensi/{id}")
    suspend fun updatePresensi(
        @Path("id") id: Int,
        @Body request: PresensiRequest
    ): ApiResponse<PresensiDto>

    @DELETE("api/presensi/{id}")
    suspend fun deletePresensi(@Path("id") id: Int): ApiResponse<Any>

    // === Rekap Kehadiran & CRUDS Gaji 8 Pertemuan ===
    @GET("api/rekap/kehadiran")
    suspend fun getRekapKehadiran(
        @Query("jadwalId") jadwalId: Int? = null,
        @Query("asistenId") asistenId: Int? = null,
        @Query("q") q: String? = null
    ): ApiResponse<List<RekapKehadiranDto>>

    @GET("api/rekap/gaji")
    suspend fun getRekapGaji(
        @Query("asistenId") asistenId: Int? = null,
        @Query("q") q: String? = null,
        @Query("status") status: String? = null
    ): ApiResponse<List<RekapGajiDto>>

    @GET("api/rekap/gaji/{id}")
    suspend fun getRekapGajiById(@Path("id") id: Int): ApiResponse<RekapGajiDto>

    @POST("api/rekap/gaji")
    suspend fun createRekapGaji(@Body request: RekapGajiMutationRequest): ApiResponse<RekapGajiDto>

    @PUT("api/rekap/gaji/{id}")
    suspend fun updateRekapGaji(
        @Path("id") id: Int,
        @Body request: RekapGajiMutationRequest
    ): ApiResponse<RekapGajiDto>

    @PUT("api/rekap/gaji/{id}/status")
    suspend fun updateStatusPembayaran(
        @Path("id") id: Int,
        @Body request: UpdatePaymentStatusRequest
    ): ApiResponse<RekapGajiDto>

    @DELETE("api/rekap/gaji/{id}")
    suspend fun deleteRekapGaji(@Path("id") id: Int): ApiResponse<Any>
}
