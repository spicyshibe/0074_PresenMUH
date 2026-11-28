package com.example.presenmuh.data.repository

import com.example.presenmuh.data.model.EnrollmentCreateRequest
import com.example.presenmuh.data.model.EnrollmentDto
import com.example.presenmuh.data.model.EnrollmentUpdateRequest
import com.example.presenmuh.data.network.ApiService

class EnrollmentRepository(private val apiService: ApiService) {

    suspend fun listEnrollments(
        jadwalId: Int? = null,
        status: String? = null,
        query: String? = null
    ): ApiResult<List<EnrollmentDto>> = safeApiCall {
        apiService.listEnrollments(
            jadwalId = jadwalId,
            status = status,
            q = query?.takeIf { it.isNotBlank() }
        ).data ?: emptyList()
    }

    suspend fun enrollSiswa(idSiswa: Int, idJadwal: Int, catatan: String? = null): ApiResult<EnrollmentDto> =
        safeApiCall {
            val resp = apiService.createEnrollment(
                EnrollmentCreateRequest(idSiswa = idSiswa, idJadwal = idJadwal, catatanEnroll = catatan)
            )
            resp.data ?: throw IllegalStateException(resp.message ?: "Gagal mendaftarkan siswa.")
        }

    suspend fun updateStatus(id: Int, status: String, catatan: String? = null): ApiResult<EnrollmentDto> =
        safeApiCall {
            val resp = apiService.updateEnrollment(id, EnrollmentUpdateRequest(status, catatan))
            resp.data ?: throw IllegalStateException(resp.message ?: "Gagal memperbarui status enrollment.")
        }

    suspend fun deleteEnrollment(id: Int): ApiResult<Unit> = safeApiCall {
        apiService.deleteEnrollment(id)
    }
}
