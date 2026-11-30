package com.example.presenmuh.data.repository

import com.example.presenmuh.data.model.RekapGajiDto
import com.example.presenmuh.data.model.RekapGajiMutationRequest
import com.example.presenmuh.data.model.RekapKehadiranDto
import com.example.presenmuh.data.model.UpdatePaymentStatusRequest
import com.example.presenmuh.data.network.ApiService

class RekapRepository(private val apiService: ApiService) {

    suspend fun getRekapKehadiran(
        jadwalId: Int? = null,
        asistenId: Int? = null,
        query: String? = null
    ): ApiResult<List<RekapKehadiranDto>> = safeApiCall {
        apiService.getRekapKehadiran(
            jadwalId = jadwalId,
            asistenId = asistenId,
            q = query?.takeIf { it.isNotBlank() }
        ).data ?: emptyList()
    }

    suspend fun getRekapGaji(
        asistenId: Int? = null,
        query: String? = null,
        status: String? = null
    ): ApiResult<List<RekapGajiDto>> = safeApiCall {
        apiService.getRekapGaji(
            asistenId = asistenId,
            q = query?.takeIf { it.isNotBlank() },
            status = status?.takeIf { it.isNotBlank() }
        ).data ?: emptyList()
    }

    suspend fun getRekapGajiById(id: Int): ApiResult<RekapGajiDto> = safeApiCall {
        apiService.getRekapGajiById(id).data
            ?: throw IllegalStateException("Data rekap gaji tidak ditemukan.")
    }

    suspend fun createRekapGaji(request: RekapGajiMutationRequest): ApiResult<RekapGajiDto> = safeApiCall {
        val resp = apiService.createRekapGaji(request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal membuat rekap gaji.")
    }

    suspend fun updateRekapGaji(id: Int, request: RekapGajiMutationRequest): ApiResult<RekapGajiDto> = safeApiCall {
        val resp = apiService.updateRekapGaji(id, request)
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal memperbarui rekap gaji.")
    }

    suspend fun updatePaymentStatus(id: Int, status: String): ApiResult<RekapGajiDto> = safeApiCall {
        val resp = apiService.updateStatusPembayaran(id, UpdatePaymentStatusRequest(status))
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal memperbarui status pembayaran.")
    }

    suspend fun deleteRekapGaji(id: Int): ApiResult<Unit> = safeApiCall {
        apiService.deleteRekapGaji(id)
    }
}
