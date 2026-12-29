package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.data.local.ValidationHelpers
import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.data.model.JadwalRequest
import com.example.presenmuh.data.model.MatakuliahDto
import com.example.presenmuh.data.model.UserDto
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.JadwalRepository
import com.example.presenmuh.data.repository.MatakuliahRepository
import com.example.presenmuh.data.repository.UserRepository
import com.example.presenmuh.ui.common.UiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JadwalUiState(
    val isLoading: Boolean = false,
    val jadwalList: List<JadwalDto> = emptyList(),
    val allSchedules: List<JadwalDto> = emptyList(),
    val selectedJadwal: JadwalDto? = null,
    val matakuliahOptions: List<MatakuliahDto> = emptyList(),
    val instrukturOptions: List<UserDto> = emptyList(),
    val asistenOptions: List<UserDto> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: UiText? = null,
    val successMessage: UiText? = null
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
            when (val uRes = userRepository.listUsers(role = AppConstants.Roles.ASDOS_INSTRUKTUR)) {
                is ApiResult.Success -> {
                    val inst = uRes.data.filter { it.status == AppConstants.TeacherStatus.INSTRUKTUR }
                    val asis = uRes.data.filter { it.status == AppConstants.TeacherStatus.ASISTEN }
                    _uiState.update { it.copy(instrukturOptions = inst, asistenOptions = asis) }
                }
                is ApiResult.Error -> _uiState.update { it.copy(errorMessage = uRes.message) }
            }
            when (val sRes = jadwalRepository.listJadwal()) {
                is ApiResult.Success -> _uiState.update { it.copy(allSchedules = sRes.data) }
                is ApiResult.Error -> _uiState.update { it.copy(errorMessage = it.errorMessage ?: sRes.message) }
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
        deskripsi: String,
        onSaved: () -> Unit
    ) {
        if (idMatakuliah == null || idMatakuliah <= 0 || hari.isBlank() ||
            jamMasuk.isBlank() || jamKeluar.isBlank() || ruangan.isBlank() || kelas.isBlank()
        ) {
            _uiState.update { it.copy(errorMessage = UiText.StringResource(R.string.err_jadwal_required)) }
            return
        }
        val cleanMasuk = jamMasuk.take(AppConstants.Bounds.TIME_HH_MM_LEN)
        val cleanKeluar = jamKeluar.take(AppConstants.Bounds.TIME_HH_MM_LEN)
        if (cleanKeluar <= cleanMasuk) {
            _uiState.update { it.copy(errorMessage = UiText.StringResource(R.string.err_jadwal_time_order)) }
            return
        }
        if (!ValidationHelpers.isDeskripsiLengthValid(deskripsi)) {
            _uiState.update {
                it.copy(
                    errorMessage = UiText.StringResource(
                        R.string.err_deskripsi_length_fmt,
                        AppConstants.Bounds.MAX_DESKRIPSI_LENGTH
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val existingSchedules = when (val sRes = jadwalRepository.listJadwal()) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(allSchedules = sRes.data) }
                    sRes.data
                }
                is ApiResult.Error -> _uiState.value.allSchedules.ifEmpty { _uiState.value.jadwalList }
            }
            val selectedTeacherIds = buildSet {
                idInstruktur?.let(::add)
                addAll(asistenIds)
            }
            val teacherNameById = (_uiState.value.instrukturOptions + _uiState.value.asistenOptions)
                .associate { it.id to it.nama }
            val conflict = ValidationHelpers.findTeacherScheduleConflict(
                editingJadwalId = jadwalId,
                hari = hari,
                jamMasuk = cleanMasuk,
                jamKeluar = cleanKeluar,
                selectedTeacherIds = selectedTeacherIds,
                teacherNameById = teacherNameById,
                existingSchedules = existingSchedules
            )
            if (conflict != null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = UiText.StringResource(
                            R.string.err_jadwal_conflict_fmt,
                            conflict.teacherName,
                            conflict.hari,
                            conflict.jamMasuk,
                            conflict.jamKeluar,
                            conflict.matakuliah
                        )
                    )
                }
                return@launch
            }
            val req = JadwalRequest(
                idMatakuliah = idMatakuliah,
                hari = hari.trim(),
                jamMasuk = cleanMasuk,
                jamKeluar = cleanKeluar,
                kelas = kelas.trim(),
                ruangan = ruangan.trim(),
                idInstruktur = idInstruktur,
                asistenIds = asistenIds,
                dynamicFields = ValidationHelpers.buildDeskripsiDynamicFields(deskripsi)
            )
            val res = if (jadwalId > 0) {
                jadwalRepository.updateJadwal(jadwalId, req)
            } else {
                jadwalRepository.createJadwal(req)
            }
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, successMessage = UiText.StringResource(R.string.msg_jadwal_saved))
                    }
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
                    _uiState.update {
                        it.copy(isLoading = false, successMessage = UiText.StringResource(R.string.msg_jadwal_deleted))
                    }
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
