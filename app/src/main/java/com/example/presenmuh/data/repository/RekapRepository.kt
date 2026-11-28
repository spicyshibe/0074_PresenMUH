package com.example.presenmuh.data.repository

import com.example.presenmuh.data.model.RekapGajiDto
import com.example.presenmuh.data.model.RekapKehadiranDto
import com.example.presenmuh.data.model.SiswaAttendanceHistoryDto
import com.example.presenmuh.data.model.SiswaClassDto
import com.example.presenmuh.data.model.UpdatePaymentStatusRequest
import com.example.presenmuh.data.network.ApiService

class RekapRepository(private val apiService: ApiService) {

    suspend fun getRekapKehadiran(jadwalId: Int? = null, asistenId: Int? = null): ApiResult<List<RekapKehadiranDto>> =
        safeApiCall {
            apiService.getRekapKehadiran(jadwalId = jadwalId, asistenId = asistenId).data ?: emptyList()
        }

    suspend fun getRekapGaji(asistenId: Int? = null, query: String? = null): ApiResult<List<RekapGajiDto>> =
        safeApiCall {
            apiService.getRekapGaji(
                asistenId = asistenId,
                q = query?.takeIf { it.isNotBlank() }
            ).data ?: emptyList()
        }

    suspend fun updatePaymentStatus(id: Int, status: String): ApiResult<RekapGajiDto> = safeApiCall {
        val resp = apiService.updateStatusPembayaran(id, UpdatePaymentStatusRequest(status))
        resp.data ?: throw IllegalStateException(resp.message ?: "Gagal memperbarui status pembayaran.")
    }
}

class SiswaRepository(private val apiService: ApiService) {

    suspend fun getMyClasses(): ApiResult<List<SiswaClassDto>> = safeApiCall {
        apiService.getSiswaClasses().data ?: emptyList()
    }

    suspend fun getMyAttendance(jadwalId: Int? = null): ApiResult<List<SiswaAttendanceHistoryDto>> =
        safeApiCall {
            apiService.getSiswaAttendance(jadwalId).data ?: emptyList()
        }
}
