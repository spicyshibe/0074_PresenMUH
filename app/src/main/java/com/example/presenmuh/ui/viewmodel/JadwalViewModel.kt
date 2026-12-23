package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.data.model.JadwalRequest
import com.example.presenmuh.data.model.MatakuliahDto
import com.example.presenmuh.data.model.UserDto
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.JadwalRepository
import com.example.presenmuh.data.repository.MatakuliahRepository
import com.example.presenmuh.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JadwalUiState(
    val isLoading: Boolean = false,
    val jadwalList: List<JadwalDto> = emptyList(),
    val selectedJadwal: JadwalDto? = null,
    val matakuliahOptions: List<MatakuliahDto> = emptyList(),
    val instrukturOptions: List<UserDto> = emptyList(),
    val asistenOptions: List<UserDto> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class JadwalViewModel(
    private val jadwalRepository: JadwalRepository,
    private val matakuliahRepository: MatakuliahRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(JadwalUiState())
    val uiState: StateFlow<JadwalUiState> = _uiState.asStateFlow()

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadJadwal(query)
    }

    fun loadJadwal(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = jadwalRepository.listJadwal(query = query)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, jadwalList = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun loadDetail(jadwalId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, selectedJadwal = null) }
            when (val res = jadwalRepository.getJadwal(jadwalId)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, selectedJadwal = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun loadFormDependencies(jadwalId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, selectedJadwal = null) }
            when (val mkRes = matakuliahRepository.listMatakuliah()) {
                is ApiResult.Success -> _uiState.update { it.copy(matakuliahOptions = mkRes.data) }
                is ApiResult.Error -> _uiState.update { it.copy(errorMessage = mkRes.message) }
            }
            when (val uRes = userRepository.listUsers(role = "ASDOS_INSTRUKTUR")) {
                is ApiResult.Success -> {
                    val inst = uRes.data.filter { it.status == "INSTRUKTUR" }
                    val asis = uRes.data.filter { it.status == "ASISTEN" }
                    _uiState.update { it.copy(instrukturOptions = inst, asistenOptions = asis) }
                }
                is ApiResult.Error -> _uiState.update { it.copy(errorMessage = uRes.message) }
            }
            if (jadwalId > 0) {
                when (val jRes = jadwalRepository.getJadwal(jadwalId)) {
                    is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, selectedJadwal = jRes.data) }
                    is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = jRes.message) }
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun saveJadwal(
        jadwalId: Int,
        idMatakuliah: Int?,
        hari: String,
        jamMasuk: String,
        jamKeluar: String,
        ruangan: String,
        kelas: String,
        idInstruktur: Int?,
        asistenIds: List<Int>,
        dynamicFields: Map<String, String>?,
        onSaved: () -> Unit
    ) {
        if (idMatakuliah == null || idMatakuliah <= 0 || hari.isBlank() || jamMasuk.isBlank() || jamKeluar.isBlank() || ruangan.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Hari, Mata Kuliah, Jam masuk, Jam keluar, dan Ruangan wajib diisi.") }
            return
        }
        val cleanMasuk = jamMasuk.take(5)
        val cleanKeluar = jamKeluar.take(5)
        if (cleanKeluar <= cleanMasuk) {
            _uiState.update { it.copy(errorMessage = "Jam keluar harus lebih besar dari Jam masuk.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = JadwalRequest(
                idMatakuliah = idMatakuliah,
                hari = hari.trim(),
                jamMasuk = cleanMasuk,
                jamKeluar = cleanKeluar,
                kelas = kelas.trim().takeIf { it.isNotBlank() },
                ruangan = ruangan.trim(),
                idInstruktur = idInstruktur,
                asistenIds = asistenIds,
                dynamicFields = dynamicFields
            )
            val res = if (jadwalId > 0) {
                jadwalRepository.updateJadwal(jadwalId, req)
            } else {
                jadwalRepository.createJadwal(req)
            }
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Jadwal mengajar berhasil disimpan.") }
                    loadJadwal()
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
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Jadwal berhasil dihapus.") }
                    loadJadwal()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun importCsv(payload: PickedFilePayload) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = jadwalRepository.importCsv(payload)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.data.message) }
                    loadJadwal()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
