package com.example.presenmuh.data.network

import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

interface ApiService {

    // === Auth ===
    @POST(AppConstants.Endpoints.AUTH_LOGIN)
    suspend fun login(@Body request: LoginRequest): ApiResponse<AuthData>

    @POST(AppConstants.Endpoints.AUTH_REFRESH)
    suspend fun refreshToken(@Body request: RefreshTokenRequest): ApiResponse<AuthData>

    @POST(AppConstants.Endpoints.AUTH_LOGOUT)
    suspend fun logout(@Body request: RefreshTokenRequest): ApiResponse<Any>

    @GET(AppConstants.Endpoints.AUTH_ME)
    suspend fun getMe(): ApiResponse<UserDto>

    // === Dashboard & Global Tarif Gaji ===
    @GET(AppConstants.Endpoints.DASHBOARD_ASDOS)
    suspend fun getAsdosDashboard(): ApiResponse<AsdosDashboardData>

    @GET(AppConstants.Endpoints.DASHBOARD_ADMIN)
    suspend fun getAdminDashboard(): ApiResponse<AdminDashboardData>

    @GET(AppConstants.Endpoints.TARIF_GAJI)
    suspend fun listTarifGaji(): ApiResponse<List<TarifGajiDto>>

    @PUT(AppConstants.Endpoints.TARIF_GAJI_BY_STATUS)
    suspend fun updateTarifGaji(
        @Path(AppConstants.Params.STATUS) status: String,
        @Body request: UpdateTarifRequest
    ): ApiResponse<TarifGajiDto>

    // === Profile ===
    @GET(AppConstants.Endpoints.PROFILE)
    suspend fun getProfile(): ApiResponse<UserDto>

    @Multipart
    @PUT(AppConstants.Endpoints.PROFILE)
    suspend fun updateProfile(
        @Part foto: MultipartBody.Part? = null,
        @Part(AppConstants.Params.PART_NAMA) nama: RequestBody? = null,
        @Part(AppConstants.Params.PART_TELEGRAM_ID) telegramId: RequestBody? = null,
        @Part(AppConstants.Params.PART_PASSWORD) password: RequestBody? = null,
        @Part(AppConstants.Params.PART_DYNAMIC_FIELDS) dynamicFields: RequestBody? = null
    ): ProfileUpdateResponse

    // === Users CRUDS + CSV (Admin) ===
    @GET(AppConstants.Endpoints.USERS)
    suspend fun listUsers(
        @Query(AppConstants.Params.STATUS) status: String? = null,
        @Query(AppConstants.Params.ROLE) role: String? = null,
        @Query(AppConstants.Params.QUERY) q: String? = null,
        @Query(AppConstants.Params.PAGE) page: Int? = null,
        @Query(AppConstants.Params.LIMIT) limit: Int? = null
    ): ApiResponse<List<UserDto>>

    @GET(AppConstants.Endpoints.USER_BY_ID)
    suspend fun getUserById(@Path(AppConstants.Params.ID) id: Int): ApiResponse<UserDto>

    @POST(AppConstants.Endpoints.USERS)
    suspend fun createUser(@Body request: UserMutationRequest): UserCreateResponse

    @PUT(AppConstants.Endpoints.USER_BY_ID)
    suspend fun updateUser(
        @Path(AppConstants.Params.ID) id: Int,
        @Body request: UserMutationRequest
    ): ApiResponse<UserDto>

    @DELETE(AppConstants.Endpoints.USER_BY_ID)
    suspend fun deleteUser(@Path(AppConstants.Params.ID) id: Int): ApiResponse<Any>

    @Multipart
    @POST(AppConstants.Endpoints.USERS_IMPORT_CSV)
    suspend fun importUsersCsv(@Part file: MultipartBody.Part): CsvImportResponse<UserDto>

    // === Matakuliah CRUDS + CSV (Admin) ===
    @GET(AppConstants.Endpoints.MATAKULIAH)
    suspend fun listMatakuliah(
        @Query(AppConstants.Params.QUERY) q: String? = null,
        @Query(AppConstants.Params.PAGE) page: Int? = null,
        @Query(AppConstants.Params.LIMIT) limit: Int? = null
    ): ApiResponse<List<MatakuliahDto>>

    @GET(AppConstants.Endpoints.MATAKULIAH_BY_ID)
    suspend fun getMatakuliahById(@Path(AppConstants.Params.ID) id: Int): ApiResponse<MatakuliahDto>

    @POST(AppConstants.Endpoints.MATAKULIAH)
    suspend fun createMatakuliah(@Body request: MatakuliahRequest): ApiResponse<MatakuliahDto>

    @PUT(AppConstants.Endpoints.MATAKULIAH_BY_ID)
    suspend fun updateMatakuliah(
        @Path(AppConstants.Params.ID) id: Int,
        @Body request: MatakuliahRequest
    ): ApiResponse<MatakuliahDto>

    @DELETE(AppConstants.Endpoints.MATAKULIAH_BY_ID)
    suspend fun deleteMatakuliah(@Path(AppConstants.Params.ID) id: Int): ApiResponse<Any>

    @Multipart
    @POST(AppConstants.Endpoints.MATAKULIAH_IMPORT_CSV)
    suspend fun importMatakuliahCsv(@Part file: MultipartBody.Part): CsvImportResponse<MatakuliahDto>

    // === Jadwal CRUDS + CSV ===
    @GET(AppConstants.Endpoints.JADWAL)
    suspend fun listJadwal(
        @Query(AppConstants.Params.QUERY) q: String? = null,
        @Query(AppConstants.Params.USER_ID) userId: Int? = null,
        @Query(AppConstants.Params.PAGE) page: Int? = null,
        @Query(AppConstants.Params.LIMIT) limit: Int? = null
    ): ApiResponse<List<JadwalDto>>

    @GET(AppConstants.Endpoints.JADWAL_BY_ID)
    suspend fun getJadwalById(@Path(AppConstants.Params.ID) id: Int): ApiResponse<JadwalDto>

    @POST(AppConstants.Endpoints.JADWAL)
    suspend fun createJadwal(@Body request: JadwalRequest): ApiResponse<JadwalDto>

    @PUT(AppConstants.Endpoints.JADWAL_BY_ID)
    suspend fun updateJadwal(
        @Path(AppConstants.Params.ID) id: Int,
        @Body request: JadwalRequest
    ): ApiResponse<JadwalDto>

    @DELETE(AppConstants.Endpoints.JADWAL_BY_ID)
    suspend fun deleteJadwal(@Path(AppConstants.Params.ID) id: Int): ApiResponse<Any>

    @Multipart
    @POST(AppConstants.Endpoints.JADWAL_IMPORT_CSV)
    suspend fun importJadwalCsv(@Part file: MultipartBody.Part): CsvImportResponse<JadwalDto>

    // === Presensi CRUDS ===
    @GET(AppConstants.Endpoints.PRESENSI)
    suspend fun listPresensi(
        @Query(AppConstants.Params.JADWAL_ID) jadwalId: Int? = null,
        @Query(AppConstants.Params.QUERY) q: String? = null,
        @Query(AppConstants.Params.PAGE) page: Int? = null,
        @Query(AppConstants.Params.LIMIT) limit: Int? = null
    ): ApiResponse<List<PresensiDto>>

    @GET(AppConstants.Endpoints.PRESENSI_BY_ID)
    suspend fun getPresensiById(@Path(AppConstants.Params.ID) id: Int): ApiResponse<PresensiDto>

    @POST(AppConstants.Endpoints.PRESENSI)
    suspend fun createPresensi(@Body request: PresensiRequest): ApiResponse<PresensiDto>

    @PUT(AppConstants.Endpoints.PRESENSI_BY_ID)
    suspend fun updatePresensi(
        @Path(AppConstants.Params.ID) id: Int,
        @Body request: PresensiRequest
    ): ApiResponse<PresensiDto>

    @DELETE(AppConstants.Endpoints.PRESENSI_BY_ID)
    suspend fun deletePresensi(@Path(AppConstants.Params.ID) id: Int): ApiResponse<Any>

    // === Rekap Gaji 8 Kolom & Arsip Cetak (Admin) ===
    @GET(AppConstants.Endpoints.REKAP_GAJI)
    suspend fun getRekapGaji(
        @Query(AppConstants.Params.BULAN_AWAL) bulanAwal: String,
        @Query(AppConstants.Params.BULAN_AKHIR) bulanAkhir: String,
        @Query(AppConstants.Params.QUERY) q: String? = null
    ): RekapGajiResponse

    @POST(AppConstants.Endpoints.REKAP_GAJI_CETAK)
    suspend fun cetakRekapGaji(@Body request: CetakGajiRequest): ApiResponse<List<RekapArsipDto>>

    @GET(AppConstants.Endpoints.REKAP_GAJI_ARSIP)
    suspend fun listRekapArsip(@Query(AppConstants.Params.QUERY) q: String? = null): ApiResponse<List<RekapArsipDto>>

    @DELETE(AppConstants.Endpoints.REKAP_GAJI_ARSIP_BY_ID)
    suspend fun deleteRekapArsip(@Path(AppConstants.Params.ID) id: Int): ApiResponse<Any>
}
