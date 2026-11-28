package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.data.model.MateriOptionDto
import com.example.presenmuh.data.model.PresensiDetailInput
import com.example.presenmuh.data.model.PresensiDto
import com.example.presenmuh.data.model.PresensiRequest
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.PresensiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChecklistStudentRow(
    val idSiswa: Int,
    val namaSiswa: String,
    val nimSiswa: String,
    val status: String = "HADIR",
    val keterangan: String = ""
)

data class PresensiUiState(
    val sessions: List<PresensiDto> = emptyList(),
    val searchQuery: String = "",
    val availableMateri: List<MateriOptionDto> = emptyList(),
    val checklist: List<ChecklistStudentRow> = emptyList(),
    val defaultPertemuanKe: Int = 1,
    val defaultTanggal: String = "",
    val defaultJamMasuk: String = "",
    val defaultCatatan: String = "",
    val defaultMateriIds: Set<Int> = emptySet(),
    val defaultDynamicFields: List<Pair<String, String>> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class PresensiViewModel(private val presensiRepository: PresensiRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(PresensiUiState())
    val uiState: StateFlow<PresensiUiState> = _uiState.asStateFlow()

    fun loadHistory(jadwalId: Int, query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, searchQuery = query) }
            when (val res = presensiRepository.listPresensi(jadwalId = jadwalId, query = query)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, sessions = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun loadForm(jadwalId: Int, presensiId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val prepRes = presensiRepository.preparePresensi(jadwalId)
            val availableTopics = if (prepRes is ApiResult.Success) prepRes.data.availableMateri else emptyList()

            if (presensiId <= 0) {
                when (prepRes) {
                    is ApiResult.Success -> {
                        val prep = prepRes.data
                        val rows = prep.activeStudents.map {
                            ChecklistStudentRow(
                                idSiswa = it.idSiswa,
                                namaSiswa = it.namaSiswa,
                                nimSiswa = it.nimSiswa,
                                status = "HADIR"
                            )
                        }
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                availableMateri = availableTopics,
                                checklist = rows,
                                defaultPertemuanKe = prep.nextPertemuanKe,
                                defaultTanggal = prep.serverTanggal,
                                defaultJamMasuk = prep.serverJamMasuk.take(5),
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
                        val rows = s.details.map {
                            ChecklistStudentRow(
                                idSiswa = it.idSiswa,
                                namaSiswa = it.namaSiswa,
                                nimSiswa = it.nimSiswa,
                                status = it.statusKehadiran,
                                keterangan = it.keterangan ?: ""
                            )
                        }
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                availableMateri = availableTopics,
                                checklist = rows,
                                defaultPertemuanKe = s.pertemuanKe,
                                defaultTanggal = s.tanggal,
                                defaultJamMasuk = s.jamMasuk.take(5),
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
        catatan: String,
        selectedMateriIds: Set<Int>,
        checklist: List<ChecklistStudentRow>,
        dynamicFields: Map<String, String>?,
        onSaved: () -> Unit
    ) {
        val pertemuan = pertemuanKeText.toIntOrNull()
        if (pertemuan == null || pertemuan <= 0 || tanggal.isBlank() || jamMasuk.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Pertemuan ke-, tanggal, dan jam masuk wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = PresensiRequest(
                idJadwal = if (presensiId == null) jadwalId else null,
                pertemuanKe = pertemuan,
                tanggal = tanggal.trim(),
                jamMasuk = jamMasuk.trim(),
                catatanKegiatan = catatan.trim().takeIf { it.isNotEmpty() },
                dynamicFields = dynamicFields,
                materiIds = selectedMateriIds.toList(),
                details = checklist.map {
                    PresensiDetailInput(
                        idSiswa = it.idSiswa,
                        statusKehadiran = it.status,
                        keterangan = it.keterangan.trim().takeIf { k -> k.isNotEmpty() }
                    )
                }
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
