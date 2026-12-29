package com.example.presenmuh.data.repository

import com.example.presenmuh.R
import com.example.presenmuh.data.model.*
import com.example.presenmuh.data.network.ApiService
import com.example.presenmuh.ui.common.UiText

class DashboardRepository(private val apiService: ApiService) {

    suspend fun getAsdosDashboard(): ApiResult<AsdosDashboardData> = safeApiCall {
        apiService.getAsdosDashboard().data
            ?: throw UiTextException(UiText.StringResource(R.string.err_dashboard_asdos))
    }

    suspend fun getAdminDashboard(): ApiResult<AdminDashboardData> = safeApiCall {
        apiService.getAdminDashboard().data
            ?: throw UiTextException(UiText.StringResource(R.string.err_dashboard_admin))
    }

    suspend fun updateTarifGaji(status: String, nominal: Long): ApiResult<TarifGajiDto> = safeApiCall {
        val resp = apiService.updateTarifGaji(status.uppercase(), UpdateTarifRequest(nominal))
        resp.data ?: throw UiTextException(
            resp.message?.takeIf { it.isNotBlank() }?.let(UiText::DynamicString)
                ?: UiText.StringResource(R.string.err_tarif_save)
        )
    }
}
