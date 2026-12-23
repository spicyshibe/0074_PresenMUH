package com.example.presenmuh.data.repository

import com.example.presenmuh.data.model.*
import com.example.presenmuh.data.network.ApiService

data class RekapGajiBundle(
    val rows: List<RekapGajiRowDto>,
    val meta: RekapGajiMetaDto
)

class RekapRepository(private val apiService: ApiService) {

    suspend fun getRekapGaji(bulanAwal: String, bulanAkhir: String, query: String? = null): ApiResult<RekapGajiBundle> =
        safeApiCall {
            val resp = apiService.getRekapGaji(bulanAwal, bulanAkhir, query?.takeIf { it.isNotBlank() })
            RekapGajiBundle(
                rows = resp.data,
                meta = resp.meta ?: RekapGajiMetaDto(bulanAwal = bulanAwal, bulanAkhir = bulanAkhir)
            )
        }

    suspend fun cetakRekapGaji(
        bulanAwal: String,
        bulanAkhir: String,
        query: String? = null,
        dynamicFields: Map<String, String>? = null
    ): ApiResult<List<RekapArsipDto>> = safeApiCall {
        val resp = apiService.cetakRekapGaji(
            CetakGajiRequest(
                bulanAwal = bulanAwal,
                bulanAkhir = bulanAkhir,
                q = query?.takeIf { it.isNotBlank() },
                dynamicFields = dynamicFields
            )
        )
        resp.data ?: emptyList()
    }

    suspend fun listArsip(query: String? = null): ApiResult<List<RekapArsipDto>> = safeApiCall {
        apiService.listRekapArsip(query?.takeIf { it.isNotBlank() }).data ?: emptyList()
    }

    suspend fun deleteArsip(id: Int): ApiResult<Unit> = safeApiCall {
        apiService.deleteRekapArsip(id)
    }
}
