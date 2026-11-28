package com.example.presenmuh.data.network

import android.content.Context
import com.example.presenmuh.data.local.FileExportManager
import com.example.presenmuh.data.local.SessionManager
import com.example.presenmuh.data.repository.*
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val sessionManager: SessionManager
    val fileExportManager: FileExportManager
    val authRepository: AuthRepository
    val userRepository: UserRepository
    val jadwalRepository: JadwalRepository
    val materiRepository: MateriRepository
    val enrollmentRepository: EnrollmentRepository
    val presensiRepository: PresensiRepository
    val rekapRepository: RekapRepository
    val siswaRepository: SiswaRepository
}

/**
 * Manual Dependency Injection container following course practical pattern (ContainerApp).
 */
class ContainerDataApp(private val context: Context) : ContainerApp {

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
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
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
    override val userRepository: UserRepository by lazy {
        UserRepository(apiService)
    }
    override val jadwalRepository: JadwalRepository by lazy {
        JadwalRepository(apiService)
    }
    override val materiRepository: MateriRepository by lazy {
        MateriRepository(apiService)
    }
    override val enrollmentRepository: EnrollmentRepository by lazy {
        EnrollmentRepository(apiService)
    }
    override val presensiRepository: PresensiRepository by lazy {
        PresensiRepository(apiService)
    }
    override val rekapRepository: RekapRepository by lazy {
        RekapRepository(apiService)
    }
    override val siswaRepository: SiswaRepository by lazy {
        SiswaRepository(apiService)
    }
}
