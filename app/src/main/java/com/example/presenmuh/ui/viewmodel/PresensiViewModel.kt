package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.data.model.MateriOptionDto
import com.example.presenmuh.data.model.PresensiDto
import com.example.presenmuh.data.model.PresensiRequest
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.JadwalRepository
import com.example.presenmuh.data.repository.PresensiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class PresensiUiState(
    val sessions: List<PresensiDto> = emptyList(),
    val schedules: List<JadwalDto> = emptyList(),
    val selectedJadwal: JadwalDto? = null,
    val searchQuery: String = "",
    val availableMateri: List<MateriOptionDto> = emptyList(),
    val defaultPertemuanKe: Int = 1,
    val defaultTanggal: String = "",
    val defaultJamMasuk: String = "",
    val defaultJamKeluar: String = "",
    val defaultStatus: String = "HADIR",
    val defaultCatatan: String = "",
    val defaultMateriIds: Set<Int> = emptySet(),
    val defaultDynamicFields: List<Pair<String, String>> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class PresensiViewModel(
    private val presensiRepository: PresensiRepository,
    private val jadwalRepository: JadwalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PresensiUiState())
    val uiState: StateFlow<PresensiUiState> = _uiState.asStateFlow()

    fun currentWibTimeHhMm(): String {
        val fmt = SimpleDateFormat("HH:mm", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        }
        return fmt.format(Date())
    }

    fun loadHistory(jadwalId: Int, query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, searchQuery = query) }
            val jadwalFilter = jadwalId.takeIf { it > 0 }
            val res = presensiRepository.listPresensi(jadwalId = jadwalFilter, query = query)
            val schedulesList = if (jadwalFilter == null) {
                when (val sRes = jadwalRepository.listJadwal()) {
                    is ApiResult.Success -> sRes.data
                    is ApiResult.Error -> emptyList()
                }
            } else {
                emptyList()
            }

            when (res) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, sessions = res.data, schedules = schedulesList)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message, schedules = schedulesList)
                }
            }
        }
    }

    fun loadForm(jadwalId: Int, presensiId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val prepRes = presensiRepository.preparePresensi(jadwalId)
            val prepData = (prepRes as? ApiResult.Success)?.data
            val availableTopics = prepData?.availableMateri ?: emptyList()

            if (presensiId <= 0) {
                when (prepRes) {
                    is ApiResult.Success -> {
                        val prep = prepRes.data
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                selectedJadwal = prep.jadwal,
                                availableMateri = availableTopics,
                                defaultPertemuanKe = prep.nextPertemuanKe,
                                defaultTanggal = prep.serverTanggal,
                                defaultJamMasuk = prep.serverJamMasuk.take(5),
                                defaultJamKeluar = "",
                                defaultStatus = "HADIR",
                                defaultCatatan = "",
                                defaultMateriIds = emptySet(),
                                defaultDynamicFields = emptyList()
                            )
                        }
                    }
                    is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = prepRes.message) }
                }
            } else {
                when (val detRes = presensiRepository.getPresensiDetail(presensiId)) {
                    is ApiResult.Success -> {
                        val s = detRes.data
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                selectedJadwal = prepData?.jadwal,
                                availableMateri = availableTopics,
                                defaultPertemuanKe = s.pertemuanKe,
                                defaultTanggal = s.tanggal.take(10),
                                defaultJamMasuk = s.jamMasuk.take(5),
                                defaultJamKeluar = s.jamKeluar?.take(5) ?: "",
                                defaultStatus = s.statusKehadiran,
                                defaultCatatan = s.catatanKegiatan ?: "",
                                defaultMateriIds = s.materiList.map { m -> m.id }.toSet(),
                                defaultDynamicFields = s.dynamicFields?.entries?.map { e -> e.key to e.value } ?: emptyList()
                            )
                        }
                    }
                    is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = detRes.message) }
                }
            }
        }
    }

    fun saveSession(
        presensiId: Int?,
        jadwalId: Int,
        pertemuanKeText: String,
        tanggal: String,
        jamMasuk: String,
        jamKeluar: String,
        statusKehadiran: String,
        catatan: String,
        selectedMateriIds: Set<Int>,
        dynamicFields: Map<String, String>?,
        onSaved: () -> Unit
    ) {
        val pertemuan = pertemuanKeText.toIntOrNull()
        val cleanMasuk = jamMasuk.trim()
        val cleanKeluar = jamKeluar.trim().takeIf { it.isNotEmpty() }

        if (pertemuan == null || pertemuan <= 0 || tanggal.isBlank() || cleanMasuk.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Pertemuan ke-, tanggal, dan jam masuk wajib diisi.") }
            return
        }
        if (cleanKeluar != null && cleanKeluar <= cleanMasuk) {
            _uiState.update { it.copy(errorMessage = "Jam keluar harus lebih besar dari jam masuk.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = PresensiRequest(
                idJadwal = if (presensiId == null) jadwalId else null,
                pertemuanKe = pertemuan,
                tanggal = tanggal.trim(),
                jamMasuk = cleanMasuk,
                jamKeluar = cleanKeluar ?: "",
                statusKehadiran = statusKehadiran,
                catatanKegiatan = catatan.trim().takeIf { it.isNotEmpty() },
                dynamicFields = dynamicFields,
                materiIds = selectedMateriIds.toList()
            )
            val res = if (presensiId == null || presensiId <= 0) {
                presensiRepository.createPresensi(req)
            } else {
                presensiRepository.updatePresensi(presensiId, req)
            }
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    onSaved()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun deleteSession(presensiId: Int, jadwalId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = presensiRepository.deletePresensi(presensiId)) {
                is ApiResult.Success -> loadHistory(jadwalId)
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
