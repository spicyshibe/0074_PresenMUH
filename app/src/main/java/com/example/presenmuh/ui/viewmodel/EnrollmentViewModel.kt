package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.data.model.EnrollmentDto
import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.data.model.UserDto
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.EnrollmentRepository
import com.example.presenmuh.data.repository.JadwalRepository
import com.example.presenmuh.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EnrollmentUiState(
    val schedules: List<JadwalDto> = emptyList(),
    val selectedJadwalId: Int? = null,
    val enrollments: List<EnrollmentDto> = emptyList(),
    val allStudents: List<UserDto> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class EnrollmentViewModel(
    private val enrollmentRepository: EnrollmentRepository,
    private val jadwalRepository: JadwalRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EnrollmentUiState())
    val uiState: StateFlow<EnrollmentUiState> = _uiState.asStateFlow()

    fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val jadwalRes = jadwalRepository.listJadwal()
            val siswaRes = userRepository.listUsers(role = "SISWA")

            if (jadwalRes is ApiResult.Success) {
                val firstId = _uiState.value.selectedJadwalId ?: jadwalRes.data.firstOrNull()?.id
                _uiState.update {
                    it.copy(
                        schedules = jadwalRes.data,
                        selectedJadwalId = firstId,
                        allStudents = if (siswaRes is ApiResult.Success) siswaRes.data else emptyList()
                    )
                }
                if (firstId != null) {
                    loadEnrollments(firstId, _uiState.value.searchQuery)
                } else {
                    _uiState.update { it.copy(isLoading = false) }
                }
            } else if (jadwalRes is ApiResult.Error) {
                _uiState.update { it.copy(isLoading = false, errorMessage = jadwalRes.message) }
            }
        }
    }

    fun selectJadwal(jadwalId: Int) {
        _uiState.update { it.copy(selectedJadwalId = jadwalId) }
        loadEnrollments(jadwalId, _uiState.value.searchQuery)
    }

    fun loadEnrollments(jadwalId: Int? = _uiState.value.selectedJadwalId, query: String = _uiState.value.searchQuery) {
        val targetId = jadwalId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, searchQuery = query) }
            when (val res = enrollmentRepository.listEnrollments(jadwalId = targetId, query = query)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, enrollments = res.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun enrollStudent(idSiswa: Int, catatan: String?) {
        val jadwalId = _uiState.value.selectedJadwalId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = enrollmentRepository.enrollSiswa(idSiswa, jadwalId, catatan?.takeIf { it.isNotBlank() })) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(infoMessage = "Siswa di-enroll (status default NONAKTIF).") }
                    loadEnrollments(jadwalId)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun toggleStatus(enrollment: EnrollmentDto) {
        val nextStatus = if (enrollment.status == "AKTIF") "NONAKTIF" else "AKTIF"
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = enrollmentRepository.updateStatus(enrollment.id, nextStatus, enrollment.catatanEnroll)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(infoMessage = "Status diubah menjadi $nextStatus.") }
                    loadEnrollments(_uiState.value.selectedJadwalId)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun deleteEnrollment(enrollmentId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = enrollmentRepository.deleteEnrollment(enrollmentId)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(infoMessage = "Siswa dihapus dari kelas.") }
                    loadEnrollments(_uiState.value.selectedJadwalId)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }
}
