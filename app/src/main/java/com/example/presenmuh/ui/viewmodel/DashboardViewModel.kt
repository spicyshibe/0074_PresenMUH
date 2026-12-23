package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.data.model.AdminAttendanceSummaryDto
import com.example.presenmuh.data.model.AsdosScheduleDto
import com.example.presenmuh.data.model.ReminderDto
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.DashboardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AsdosDashboardUiState(
    val isLoading: Boolean = false,
    val schedules: List<AsdosScheduleDto> = emptyList(),
    val reminder: ReminderDto? = null,
    val errorMessage: String? = null
)

data class AdminDashboardUiState(
    val isLoading: Boolean = false,
    val attendanceSummary: List<AdminAttendanceSummaryDto> = emptyList(),
    val tarifInstruktur: Long = 100000L,
    val tarifAsisten: Long = 75000L,
    val errorMessage: String? = null,
    val successMessage: String? = null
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
                            tarifInstruktur = map["INSTRUKTUR"]?.nominalPerPertemuan ?: it.tarifInstruktur,
                            tarifAsisten = map["ASISTEN"]?.nominalPerPertemuan ?: it.tarifAsisten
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
        val digitsOnly = nominalText.replace(".", "").replace(",", "").replace("Rp", "").trim()
        val parsed = digitsOnly.toLongOrNull()
        if (parsed == null || parsed < 0L) {
            _adminState.update { it.copy(errorMessage = "Nominal gaji $status tidak valid.") }
            return
        }
        viewModelScope.launch {
            _adminState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val res = dashboardRepository.updateTarifGaji(status, parsed)) {
                is ApiResult.Success -> {
                    _adminState.update { st ->
                        st.copy(
                            isLoading = false,
                            tarifInstruktur = if (status.equals("INSTRUKTUR", true)) res.data.nominalPerPertemuan else st.tarifInstruktur,
                            tarifAsisten = if (status.equals("ASISTEN", true)) res.data.nominalPerPertemuan else st.tarifAsisten,
                            successMessage = "Tarif Gaji ${status.lowercase().replaceFirstChar { c -> c.uppercase() }} berhasil disimpan."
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
