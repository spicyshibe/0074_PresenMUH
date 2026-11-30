package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.data.model.JadwalPertemuanDto
import com.example.presenmuh.data.model.JadwalPertemuanUpdateRequest
import com.example.presenmuh.data.model.JadwalRequest
import com.example.presenmuh.data.model.UserDto
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.JadwalRepository
import com.example.presenmuh.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JadwalUiState(
    val schedules: List<JadwalDto> = emptyList(),
    val selectedSchedule: JadwalDto? = null,
    val assistants: List<UserDto> = emptyList(),
    val searchQuery: String = "",
    val pertemuanList: List<JadwalPertemuanDto> = emptyList(),
    val selectedPertemuan: JadwalPertemuanDto? = null,
    val pertemuanSearchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class JadwalViewModel(
    private val jadwalRepository: JadwalRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(JadwalUiState())
    val uiState: StateFlow<JadwalUiState> = _uiState.asStateFlow()

    fun loadSchedules(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, searchQuery = query) }
            when (val res = jadwalRepository.listJadwal(query = query)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, schedules = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun loadFormDependencies(jadwalId: Int, isAdmin: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            if (isAdmin) {
                val asRes = userRepository.listUsers(role = "ASISTEN")
                if (asRes is ApiResult.Success) {
                    _uiState.update { it.copy(assistants = asRes.data) }
                }
            }
            if (jadwalId > 0) {
                when (val res = jadwalRepository.getJadwal(jadwalId)) {
                    is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, selectedSchedule = res.data) }
                    is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            } else {
                _uiState.update { it.copy(isLoading = false, selectedSchedule = null) }
            }
        }
    }

    fun saveJadwal(
        jadwalId: Int?,
        idAsisten: Int?,
        matakuliah: String,
        kelas: String,
        hari: String,
        jamMulai: String,
        jamSelesai: String,
        ruangan: String,
        targetPertemuanText: String,
        tarifText: String,
        dynamicFields: Map<String, String>?,
        onSaved: () -> Unit
    ) {
        if (idAsisten == null || idAsisten <= 0) {
            _uiState.update { it.copy(errorMessage = "Asisten pengampu mata kuliah wajib dipilih.") }
            return
        }
        if (matakuliah.isBlank() || kelas.isBlank() || hari.isBlank() || jamMulai.isBlank() || jamSelesai.isBlank() || ruangan.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Semua field mata kuliah dan jadwal wajib diisi.") }
            return
        }
        if (jamSelesai.trim() <= jamMulai.trim()) {
            _uiState.update { it.copy(errorMessage = "Jam selesai harus lebih besar dari jam mulai.") }
            return
        }
        val target = targetPertemuanText.toIntOrNull() ?: 8
        val tarif = tarifText.toLongOrNull() ?: -1L
        if (target <= 0 || tarif < 0L) {
            _uiState.update { it.copy(errorMessage = "Target pertemuan dan tarif harus bernilai valid.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = JadwalRequest(
                idAsisten = idAsisten,
                matakuliah = matakuliah.trim(),
                kelas = kelas.trim(),
                hari = hari.trim(),
                jamMulai = jamMulai.trim(),
                jamSelesai = jamSelesai.trim(),
                ruangan = ruangan.trim(),
                targetPertemuan = target,
                tarifPerPertemuan = tarif,
                dynamicFields = dynamicFields
            )
            val res = if (jadwalId == null || jadwalId <= 0) {
                jadwalRepository.createJadwal(req)
            } else {
                jadwalRepository.updateJadwal(jadwalId, req)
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

    fun deleteJadwal(jadwalId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = jadwalRepository.deleteJadwal(jadwalId)) {
                is ApiResult.Success -> loadSchedules()
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun loadPertemuan(jadwalId: Int, query: String = _uiState.value.pertemuanSearchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, pertemuanSearchQuery = query) }
            val jRes = jadwalRepository.getJadwal(jadwalId)
            val pRes = jadwalRepository.listPertemuanJadwal(jadwalId = jadwalId, query = query)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    selectedSchedule = if (jRes is ApiResult.Success) jRes.data else it.selectedSchedule,
                    pertemuanList = if (pRes is ApiResult.Success) pRes.data else emptyList(),
                    errorMessage = (pRes as? ApiResult.Error)?.message ?: (jRes as? ApiResult.Error)?.message
                )
            }
        }
    }

    fun loadPertemuanDetail(jadwalId: Int, pertemuanId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = jadwalRepository.listPertemuanJadwal(jadwalId = jadwalId)) {
                is ApiResult.Success -> {
                    val target = res.data.find { it.id == pertemuanId }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pertemuanList = res.data,
                            selectedPertemuan = target,
                            errorMessage = if (target == null) "Jadwal pertemuan tidak ditemukan." else null
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun updatePertemuan(
        jadwalId: Int,
        pertemuanId: Int,
        hari: String,
        tanggalPertemuan: String,
        jamMulai: String,
        jamSelesai: String,
        ruangan: String,
        catatanPerubahan: String,
        dynamicFields: Map<String, String>?,
        onSaved: () -> Unit
    ) {
        if (hari.isBlank() || jamMulai.isBlank() || jamSelesai.isBlank() || ruangan.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Hari, jam mulai, jam selesai, dan ruangan wajib diisi.") }
            return
        }
        if (jamSelesai.trim() <= jamMulai.trim()) {
            _uiState.update { it.copy(errorMessage = "Jam selesai harus lebih besar dari jam mulai.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = JadwalPertemuanUpdateRequest(
                hari = hari.trim(),
                tanggalPertemuan = tanggalPertemuan.trim().takeIf { it.isNotEmpty() },
                jamMulai = jamMulai.trim(),
                jamSelesai = jamSelesai.trim(),
                ruangan = ruangan.trim(),
                catatanPerubahan = catatanPerubahan.trim().takeIf { it.isNotEmpty() },
                dynamicFields = dynamicFields
            )
            when (val res = jadwalRepository.updatePertemuanJadwal(jadwalId, pertemuanId, req)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    onSaved()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
