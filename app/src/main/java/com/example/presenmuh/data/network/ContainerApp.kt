package com.example.presenmuh.data.network

import android.content.Context
import com.example.presenmuh.data.local.AppConfig
import com.example.presenmuh.data.local.FileExportManager
import com.example.presenmuh.data.local.SessionManager
import com.example.presenmuh.data.repository.*
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val context: Context
    val sessionManager: SessionManager
    val fileExportManager: FileExportManager
    val authRepository: AuthRepository
    val dashboardRepository: DashboardRepository
    val profileRepository: ProfileRepository
    val userRepository: UserRepository
    val matakuliahRepository: MatakuliahRepository
    val jadwalRepository: JadwalRepository
    val presensiRepository: PresensiRepository
    val rekapRepository: RekapRepository
}

class ContainerDataApp(override val context: Context) : ContainerApp {

    override val sessionManager: SessionManager by lazy {
        SessionManager(context)
    }

    override val fileExportManager: FileExportManager by lazy {
        FileExportManager(context)
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .connectTimeout(AppConfig.httpConnectTimeoutSeconds, TimeUnit.SECONDS)
            .readTimeout(AppConfig.httpReadTimeoutSeconds, TimeUnit.SECONDS)
            .writeTimeout(AppConfig.httpWriteTimeoutSeconds, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(sessionManager))
            .authenticator(TokenAuthenticator(sessionManager))
            .addInterceptor(logging)
            .build()
    }

    private val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(sessionManager.getBaseUrl())
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    override val authRepository: AuthRepository by lazy {
        AuthRepository(apiService, sessionManager)
    }
    override val dashboardRepository: DashboardRepository by lazy {
        DashboardRepository(apiService)
    }
    override val profileRepository: ProfileRepository by lazy {
        ProfileRepository(apiService, sessionManager)
    }
    override val userRepository: UserRepository by lazy {
        UserRepository(apiService)
    }
    override val matakuliahRepository: MatakuliahRepository by lazy {
        MatakuliahRepository(apiService)
    }
    override val jadwalRepository: JadwalRepository by lazy {
        JadwalRepository(apiService)
    }
    override val presensiRepository: PresensiRepository by lazy {
        PresensiRepository(apiService)
    }
    override val rekapRepository: RekapRepository by lazy {
        RekapRepository(apiService)
    }
}
