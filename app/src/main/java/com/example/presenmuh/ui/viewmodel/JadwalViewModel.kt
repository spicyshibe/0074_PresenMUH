package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.data.model.JadwalPertemuanDto
import com.example.presenmuh.data.model.JadwalPertemuanMutationRequest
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
    val nextPertemuanKe: Int = 1,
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
        val target = targetPertemuanText.toIntOrNull() ?: 16
        val tarif = tarifText.toLongOrNull() ?: -1L
        if (target !in 1..16 || tarif < 0L) {
            _uiState.update { it.copy(errorMessage = "Target pertemuan harus 1-16 dan tarif harus >= 0.") }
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
            val meetings = if (pRes is ApiResult.Success) pRes.data else emptyList()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    selectedSchedule = if (jRes is ApiResult.Success) jRes.data else it.selectedSchedule,
                    pertemuanList = meetings,
                    errorMessage = (pRes as? ApiResult.Error)?.message ?: (jRes as? ApiResult.Error)?.message
                )
            }
        }
    }

    fun loadPertemuanDetail(jadwalId: Int, pertemuanId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, selectedPertemuan = null) }
            val jRes = jadwalRepository.getJadwal(jadwalId)
            val pRes = jadwalRepository.listPertemuanJadwal(jadwalId = jadwalId)
            when (pRes) {
                is ApiResult.Success -> {
                    val used = pRes.data.map { it.pertemuanKe }.toSet()
                    val nextKe = (1..16).firstOrNull { it !in used } ?: 16
                    val target = if (pertemuanId > 0) pRes.data.find { it.id == pertemuanId } else null
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedSchedule = (jRes as? ApiResult.Success)?.data ?: it.selectedSchedule,
                            pertemuanList = pRes.data,
                            selectedPertemuan = target,
                            nextPertemuanKe = nextKe,
                            errorMessage = if (pertemuanId > 0 && target == null) {
                                "Jadwal pertemuan tidak ditemukan."
                            } else {
                                (jRes as? ApiResult.Error)?.message
                            }
                        )
                    }
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        selectedSchedule = (jRes as? ApiResult.Success)?.data ?: it.selectedSchedule,
                        errorMessage = pRes.message
                    )
                }
            }
        }
    }

    fun savePertemuan(
        jadwalId: Int,
        pertemuanId: Int?,
        pertemuanKeText: String,
        hari: String,
        tanggalPertemuan: String,
        jamMulai: String,
        jamSelesai: String,
        ruangan: String,
        judulMateri: String,
        deskripsiMateri: String,
        catatanPerubahan: String,
        dynamicFields: Map<String, String>?,
        onSaved: () -> Unit
    ) {
        val isCreate = pertemuanId == null || pertemuanId <= 0
        val pertemuanKe = if (isCreate) pertemuanKeText.toIntOrNull() else null
        if (isCreate && (pertemuanKe == null || pertemuanKe !in 1..16)) {
            _uiState.update { it.copy(errorMessage = "Pertemuan ke- harus bernilai antara 1 sampai 16.") }
            return
        }
        if (judulMateri.isBlank() || hari.isBlank() || jamMulai.isBlank() || jamSelesai.isBlank() || ruangan.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Judul materi, hari, jam mulai/selesai, dan ruangan wajib diisi.") }
            return
        }
        if (jamSelesai.trim() <= jamMulai.trim()) {
            _uiState.update { it.copy(errorMessage = "Jam selesai harus lebih besar dari jam mulai.") }
            return
        }
        val cleanTanggal = tanggalPertemuan.trim()
        if (cleanTanggal.isNotEmpty() && !Regex("""^\d{4}-\d{2}-\d{2}$""").matches(cleanTanggal)) {
            _uiState.update { it.copy(errorMessage = "Format tanggal harus YYYY-MM-DD.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = JadwalPertemuanMutationRequest(
                pertemuanKe = pertemuanKe,
                hari = hari.trim(),
                tanggalPertemuan = cleanTanggal.takeIf { it.isNotEmpty() },
                jamMulai = jamMulai.trim(),
                jamSelesai = jamSelesai.trim(),
                ruangan = ruangan.trim(),
                judulMateri = judulMateri.trim(),
                deskripsiMateri = deskripsiMateri.trim().takeIf { it.isNotEmpty() },
                catatanPerubahan = catatanPerubahan.trim().takeIf { it.isNotEmpty() },
                dynamicFields = dynamicFields
            )
            val res = if (isCreate) {
                jadwalRepository.createPertemuanJadwal(jadwalId, req)
            } else {
                jadwalRepository.updatePertemuanJadwal(jadwalId, pertemuanId!!, req)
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

    fun deletePertemuan(jadwalId: Int, pertemuanId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = jadwalRepository.deletePertemuanJadwal(jadwalId, pertemuanId)) {
                is ApiResult.Success -> loadPertemuan(jadwalId)
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
