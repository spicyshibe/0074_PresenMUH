package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.PeriodDefaults
import com.example.presenmuh.data.local.ValidationHelpers
import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.data.model.PresensiDto
import com.example.presenmuh.data.model.PresensiRequest
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.JadwalRepository
import com.example.presenmuh.data.repository.PresensiRepository
import com.example.presenmuh.ui.common.UiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PresensiUiState(
    val isLoading: Boolean = false,
    val list: List<PresensiDto> = emptyList(),
    val selected: PresensiDto? = null,
    val scheduleOptions: List<JadwalDto> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: UiText? = null,
    val successMessage: UiText? = null
)

class PresensiViewModel(
    private val presensiRepository: PresensiRepository,
    private val jadwalRepository: JadwalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PresensiUiState())
    val uiState: StateFlow<PresensiUiState> = _uiState.asStateFlow()

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadPresensi(query)
    }

    fun loadPresensi(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = presensiRepository.listPresensi(query = query)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, list = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun loadDetail(presensiId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, selected = null) }
            when (val res = presensiRepository.getPresensi(presensiId)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, selected = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun loadFormDependencies(presensiId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, selected = null) }
            when (val jRes = jadwalRepository.listJadwal()) {
                is ApiResult.Success -> _uiState.update { it.copy(scheduleOptions = jRes.data) }
                is ApiResult.Error -> _uiState.update { it.copy(errorMessage = jRes.message) }
            }
            if (presensiId > 0) {
                when (val pRes = presensiRepository.getPresensi(presensiId)) {
                    is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, selected = pRes.data) }
                    is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = pRes.message) }
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun validateTimeRange(selectedSchedule: JadwalDto?, jamMasuk: String, jamKeluar: String): UiText? {
        if (!jamMasuk.matches(AppConstants.Format.TIME_REGEX) || !jamKeluar.matches(AppConstants.Format.TIME_REGEX)) {
            return UiText.StringResource(R.string.err_presensi_time_format)
        }
        val minJadwal = selectedSchedule?.jamMasuk?.take(AppConstants.Bounds.TIME_HH_MM_LEN)
        if (!minJadwal.isNullOrBlank() && jamMasuk < minJadwal) {
            return UiText.StringResource(R.string.err_presensi_min_start_fmt, minJadwal)
        }
        if (jamKeluar <= jamMasuk) {
            return UiText.StringResource(R.string.err_presensi_time_order)
        }
        return null
    }

    fun savePresensi(
        presensiId: Int,
        selectedSchedule: JadwalDto?,
        tanggalIsoOrDmy: String,
        materi: String,
        jamMasuk: String,
        jamKeluar: String,
        deskripsi: String,
        onSaved: () -> Unit
    ) {
        if (selectedSchedule == null || tanggalIsoOrDmy.isBlank() || materi.isBlank()) {
            _uiState.update { it.copy(errorMessage = UiText.StringResource(R.string.err_presensi_required)) }
            return
        }
        if (!PeriodDefaults.isAttendanceDateReasonable(tanggalIsoOrDmy)) {
            val (minIso, maxIso) = PeriodDefaults.attendanceDateBoundsIso()
            _uiState.update {
                it.copy(
                    errorMessage = UiText.StringResource(
                        R.string.err_presensi_date_out_of_range_fmt,
                        PeriodDefaults.isoToDmy(minIso),
                        PeriodDefaults.isoToDmy(maxIso)
                    )
                )
            }
            return
        }
        val timeErr = validateTimeRange(selectedSchedule, jamMasuk, jamKeluar)
        if (timeErr != null) {
            _uiState.update { it.copy(errorMessage = timeErr) }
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
            val req = PresensiRequest(
                idJadwal = selectedSchedule.id,
                tanggal = tanggalIsoOrDmy.trim(),
                materi = materi.trim(),
                jamMasuk = jamMasuk.trim(),
                jamKeluar = jamKeluar.trim(),
                dynamicFields = ValidationHelpers.buildDeskripsiDynamicFields(deskripsi)
            )
            val res = if (presensiId > 0) {
                presensiRepository.updatePresensi(presensiId, req)
            } else {
                presensiRepository.createPresensi(req)
            }
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, successMessage = UiText.StringResource(R.string.msg_presensi_saved))
                    }
                    loadPresensi()
                    onSaved()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun deletePresensi(presensiId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = presensiRepository.deletePresensi(presensiId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, successMessage = UiText.StringResource(R.string.msg_presensi_deleted))
                    }
                    loadPresensi()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
