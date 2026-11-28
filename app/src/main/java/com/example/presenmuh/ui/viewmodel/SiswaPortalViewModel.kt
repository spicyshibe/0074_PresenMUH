package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.data.model.SiswaAttendanceHistoryDto
import com.example.presenmuh.data.model.SiswaClassDto
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.SiswaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SiswaPortalUiState(
    val classes: List<SiswaClassDto> = emptyList(),
    val attendanceHistory: List<SiswaAttendanceHistoryDto> = emptyList(),
    val selectedJadwalId: Int? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class SiswaPortalViewModel(private val siswaRepository: SiswaRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SiswaPortalUiState())
    val uiState: StateFlow<SiswaPortalUiState> = _uiState.asStateFlow()

    fun loadPortal(jadwalId: Int? = _uiState.value.selectedJadwalId) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, selectedJadwalId = jadwalId) }
            val classRes = siswaRepository.getMyClasses()
            val attRes = siswaRepository.getMyAttendance(jadwalId)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    classes = if (classRes is ApiResult.Success) classRes.data else it.classes,
                    attendanceHistory = if (attRes is ApiResult.Success) attRes.data else emptyList(),
                    errorMessage = (classRes as? ApiResult.Error)?.message ?: (attRes as? ApiResult.Error)?.message
                )
            }
        }
    }

    fun filterByClass(jadwalId: Int?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, selectedJadwalId = jadwalId) }
            when (val res = siswaRepository.getMyAttendance(jadwalId)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, attendanceHistory = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }
}
