package com.example.presenmuh.data.repository

import com.example.presenmuh.data.model.*
import com.example.presenmuh.data.network.ApiService

class DashboardRepository(private val apiService: ApiService) {

    suspend fun getAsdosDashboard(): ApiResult<AsdosDashboardData> = safeApiCall {
        apiService.getAsdosDashboard().data
            ?: throw IllegalStateException("Gagal memuat Dashboard Asdos.")
    }

    suspend fun getAdminDashboard(): ApiResult<AdminDashboardData> = safeApiCall {
        apiService.getAdminDashboard().data
            ?: throw IllegalStateException("Gagal memuat Dashboard Admin.")
    }

    suspend fun updateTarifGaji(status: String, nominal: Long): ApiResult<TarifGajiDto> = safeApiCall {
        val resp = apiService.updateTarifGaji(status.uppercase(), UpdateTarifRequest(nominal))
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal menyimpan tarif gaji.")
    }
}
