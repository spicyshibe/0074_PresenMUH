package com.example.presenmuh.data.network

import com.example.presenmuh.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

interface ApiService {

    // === Auth ===
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<AuthData>

    @POST("api/auth/refresh-token")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): ApiResponse<AuthData>

    @POST("api/auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest): ApiResponse<Any>

    @GET("api/auth/me")
    suspend fun getMe(): ApiResponse<UserDto>

    // === Dashboard & Global Tarif Gaji ===
    @GET("api/dashboard/asdos")
    suspend fun getAsdosDashboard(): ApiResponse<AsdosDashboardData>

    @GET("api/dashboard/admin")
    suspend fun getAdminDashboard(): ApiResponse<AdminDashboardData>

    @GET("api/tarif-gaji")
    suspend fun listTarifGaji(): ApiResponse<List<TarifGajiDto>>

    @PUT("api/tarif-gaji/{status}")
    suspend fun updateTarifGaji(
        @Path("status") status: String,
        @Body request: UpdateTarifRequest
    ): ApiResponse<TarifGajiDto>

    // === Profile ===
    @GET("api/profile")
    suspend fun getProfile(): ApiResponse<UserDto>

    @Multipart
    @PUT("api/profile")
    suspend fun updateProfile(
        @Part foto: MultipartBody.Part? = null,
        @Part("nama") nama: RequestBody? = null,
        @Part("telegram_id") telegramId: RequestBody? = null,
        @Part("password") password: RequestBody? = null,
        @Part("dynamic_fields") dynamicFields: RequestBody? = null
    ): ProfileUpdateResponse

    // === Users CRUDS + CSV (Admin) ===
    @GET("api/users")
    suspend fun listUsers(
        @Query("status") status: String? = null,
        @Query("role") role: String? = null,
        @Query("q") q: String? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): ApiResponse<List<UserDto>>

    @GET("api/users/{id}")
    suspend fun getUserById(@Path("id") id: Int): ApiResponse<UserDto>

    @POST("api/users")
    suspend fun createUser(@Body request: UserMutationRequest): UserCreateResponse

    @PUT("api/users/{id}")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body request: UserMutationRequest
    ): ApiResponse<UserDto>

    @DELETE("api/users/{id}")
    suspend fun deleteUser(@Path("id") id: Int): ApiResponse<Any>

    @Multipart
    @POST("api/users/import-csv")
    suspend fun importUsersCsv(@Part file: MultipartBody.Part): CsvImportResponse<UserDto>

    // === Matakuliah CRUDS + CSV (Admin) ===
    @GET("api/matakuliah")
    suspend fun listMatakuliah(
        @Query("q") q: String? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): ApiResponse<List<MatakuliahDto>>

    @GET("api/matakuliah/{id}")
    suspend fun getMatakuliahById(@Path("id") id: Int): ApiResponse<MatakuliahDto>

    @POST("api/matakuliah")
    suspend fun createMatakuliah(@Body request: MatakuliahRequest): ApiResponse<MatakuliahDto>

    @PUT("api/matakuliah/{id}")
    suspend fun updateMatakuliah(
        @Path("id") id: Int,
        @Body request: MatakuliahRequest
    ): ApiResponse<MatakuliahDto>

    @DELETE("api/matakuliah/{id}")
    suspend fun deleteMatakuliah(@Path("id") id: Int): ApiResponse<Any>

    @Multipart
    @POST("api/matakuliah/import-csv")
    suspend fun importMatakuliahCsv(@Part file: MultipartBody.Part): CsvImportResponse<MatakuliahDto>

    // === Jadwal CRUDS + CSV ===
    @GET("api/jadwal")
    suspend fun listJadwal(
        @Query("q") q: String? = null,
        @Query("userId") userId: Int? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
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

    @Multipart
    @POST("api/jadwal/import-csv")
    suspend fun importJadwalCsv(@Part file: MultipartBody.Part): CsvImportResponse<JadwalDto>

    // === Presensi CRUDS ===
    @GET("api/presensi")
    suspend fun listPresensi(
        @Query("jadwalId") jadwalId: Int? = null,
        @Query("q") q: String? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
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

    // === Rekap Gaji 8 Kolom & Arsip Cetak (Admin) ===
    @GET("api/rekap/gaji")
    suspend fun getRekapGaji(
        @Query("bulanAwal") bulanAwal: String,
        @Query("bulanAkhir") bulanAkhir: String,
        @Query("q") q: String? = null
    ): RekapGajiResponse

    @POST("api/rekap/gaji/cetak")
    suspend fun cetakRekapGaji(@Body request: CetakGajiRequest): ApiResponse<List<RekapArsipDto>>

    @GET("api/rekap/gaji/arsip")
    suspend fun listRekapArsip(@Query("q") q: String? = null): ApiResponse<List<RekapArsipDto>>

    @DELETE("api/rekap/gaji/{id}")
    suspend fun deleteRekapArsip(@Path("id") id: Int): ApiResponse<Any>
}
