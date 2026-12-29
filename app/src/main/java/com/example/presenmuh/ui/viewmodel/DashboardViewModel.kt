package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConfig
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.ValidationHelpers
import com.example.presenmuh.data.model.AdminAttendanceSummaryDto
import com.example.presenmuh.data.model.AsdosScheduleDto
import com.example.presenmuh.data.model.ReminderDto
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.DashboardRepository
import com.example.presenmuh.ui.common.UiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AsdosDashboardUiState(
    val isLoading: Boolean = false,
    val schedules: List<AsdosScheduleDto> = emptyList(),
    val reminder: ReminderDto? = null,
    val errorMessage: UiText? = null
)

data class AdminDashboardUiState(
    val isLoading: Boolean = false,
    val attendanceSummary: List<AdminAttendanceSummaryDto> = emptyList(),
    val tarifInstruktur: Long = AppConfig.defaultTarifInstruktur,
    val tarifAsisten: Long = AppConfig.defaultTarifAsisten,
    val errorMessage: UiText? = null,
    val successMessage: UiText? = null
)

class DashboardViewModel(
    private val dashboardRepository: DashboardRepository
) : ViewModel() {

    private val _asdosState = MutableStateFlow(AsdosDashboardUiState())
    val asdosState: StateFlow<AsdosDashboardUiState> = _asdosState.asStateFlow()

    private val _adminState = MutableStateFlow(AdminDashboardUiState())
    val adminState: StateFlow<AdminDashboardUiState> = _adminState.asStateFlow()

    fun loadAsdosDashboard() {
        viewModelScope.launch {
            _asdosState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = dashboardRepository.getAsdosDashboard()) {
                is ApiResult.Success -> {
                    _asdosState.update {
                        it.copy(
                            isLoading = false,
                            schedules = res.data.schedules,
                            reminder = res.data.reminder
                        )
                    }
                }
                is ApiResult.Error -> {
                    _asdosState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun loadAdminDashboard() {
        viewModelScope.launch {
            _adminState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = dashboardRepository.getAdminDashboard()) {
                is ApiResult.Success -> {
                    val map = res.data.tarifGaji.associateBy { it.statusPengajar.uppercase() }
                    _adminState.update {
                        it.copy(
                            isLoading = false,
                            attendanceSummary = res.data.attendanceSummary,
                            tarifInstruktur = map[AppConstants.TeacherStatus.INSTRUKTUR]?.nominalPerPertemuan
                                ?: it.tarifInstruktur,
                            tarifAsisten = map[AppConstants.TeacherStatus.ASISTEN]?.nominalPerPertemuan
                                ?: it.tarifAsisten
                        )
                    }
                }
                is ApiResult.Error -> {
                    _adminState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun updateTarif(status: String, nominalText: String) {
        val digitsOnly = ValidationHelpers.sanitizeTarifDigits(nominalText)
        val parsed = digitsOnly.toLongOrNull()
        if (parsed == null || parsed < 0L) {
            _adminState.update { it.copy(errorMessage = UiText.StringResource(R.string.err_tarif_invalid_fmt, status)) }
            return
        }
        val currentState = _adminState.value
        val isInstruktur = status.equals(AppConstants.TeacherStatus.INSTRUKTUR, ignoreCase = true)
        val isAsisten = status.equals(AppConstants.TeacherStatus.ASISTEN, ignoreCase = true)
        if (isAsisten && parsed > currentState.tarifInstruktur) {
            _adminState.update {
                it.copy(
                    errorMessage = UiText.StringResource(
                        R.string.err_tarif_asisten_exceeds_fmt,
                        ValidationHelpers.formatTarifWithDecimal(parsed.toString()),
                        ValidationHelpers.formatTarifWithDecimal(currentState.tarifInstruktur.toString())
                    )
                )
            }
            return
        }
        if (isInstruktur && parsed < currentState.tarifAsisten) {
            _adminState.update {
                it.copy(
                    errorMessage = UiText.StringResource(
                        R.string.err_tarif_instruktur_below_asisten_fmt,
                        ValidationHelpers.formatTarifWithDecimal(parsed.toString()),
                        ValidationHelpers.formatTarifWithDecimal(currentState.tarifAsisten.toString())
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            _adminState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val res = dashboardRepository.updateTarifGaji(status, parsed)) {
                is ApiResult.Success -> {
                    val displayStatus = status.lowercase().replaceFirstChar { c -> c.uppercase() }
                    _adminState.update { st ->
                        st.copy(
                            isLoading = false,
                            tarifInstruktur = if (status.equals(AppConstants.TeacherStatus.INSTRUKTUR, true)) {
                                res.data.nominalPerPertemuan
                            } else {
                                st.tarifInstruktur
                            },
                            tarifAsisten = if (status.equals(AppConstants.TeacherStatus.ASISTEN, true)) {
                                res.data.nominalPerPertemuan
                            } else {
                                st.tarifAsisten
                            },
                            successMessage = UiText.StringResource(R.string.msg_tarif_saved_fmt, displayStatus)
                        )
                    }
                }
                is ApiResult.Error -> {
                    _adminState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun clearMessages() {
        _asdosState.update { it.copy(errorMessage = null) }
        _adminState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
