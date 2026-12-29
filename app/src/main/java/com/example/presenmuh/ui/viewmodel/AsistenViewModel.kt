package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.data.local.ValidationHelpers
import com.example.presenmuh.data.model.*
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.JadwalRepository
import com.example.presenmuh.data.repository.UserRepository
import com.example.presenmuh.ui.common.UiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PenggunaUiState(
    val isLoading: Boolean = false,
    val users: List<UserDto> = emptyList(),
    val selectedUser: UserDto? = null,
    val scheduleOptions: List<JadwalDto> = emptyList(),
    val searchQuery: String = "",
    val errorMessage: UiText? = null,
    val successMessage: UiText? = null,
    val oneTimeCredentials: List<GeneratedCredentialDto> = emptyList()
)

class AsistenViewModel(
    private val userRepository: UserRepository,
    private val jadwalRepository: JadwalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PenggunaUiState())
    val uiState: StateFlow<PenggunaUiState> = _uiState.asStateFlow()

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadUsers(query)
    }

    fun loadUsers(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = userRepository.listUsers(role = AppConstants.Roles.ASDOS_INSTRUKTUR, query = query)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, users = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun loadFormDependencies(userId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, selectedUser = null) }
            when (val jRes = jadwalRepository.listJadwal()) {
                is ApiResult.Success -> _uiState.update { it.copy(scheduleOptions = jRes.data) }
                is ApiResult.Error -> _uiState.update { it.copy(errorMessage = jRes.message) }
            }
            if (userId > 0) {
                when (val uRes = userRepository.getUser(userId)) {
                    is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, selectedUser = uRes.data) }
                    is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = uRes.message) }
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun loadUserDetail(userId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, selectedUser = null) }
            when (val res = userRepository.getUser(userId)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, selectedUser = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun saveUser(
        userId: Int,
        nama: String,
        status: String,
        jadwalIds: List<Int>,
        customUsername: String,
        customPassword: String,
        deskripsi: String,
        onCreatedOrUpdated: () -> Unit
    ) {
        if (nama.isBlank()) {
            _uiState.update { it.copy(errorMessage = UiText.StringResource(R.string.err_user_name_blank)) }
            return
        }
        if (!ValidationHelpers.isLettersAndSpacesOnly(nama)) {
            _uiState.update { it.copy(errorMessage = UiText.StringResource(R.string.err_user_name_letters_only)) }
            return
        }
        if (customPassword.isNotBlank() && customPassword.length < AppConstants.Bounds.MIN_PASSWORD_LENGTH) {
            _uiState.update {
                it.copy(
                    errorMessage = UiText.StringResource(
                        R.string.err_user_password_min_fmt,
                        AppConstants.Bounds.MIN_PASSWORD_LENGTH
                    )
                )
            }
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
        val cleanName = ValidationHelpers.normalizeName(nama)
        val selectedSchedules = _uiState.value.scheduleOptions.filter { it.id in jadwalIds }
        val conflictPair = ValidationHelpers.findSelfAssignedScheduleConflict(selectedSchedules)
        if (conflictPair != null) {
            val (first, second) = conflictPair
            _uiState.update {
                it.copy(
                    errorMessage = UiText.StringResource(
                        R.string.err_jadwal_conflict_fmt,
                        cleanName,
                        second.hari,
                        second.jamMasuk.take(AppConstants.Bounds.TIME_HH_MM_LEN),
                        second.jamKeluar.take(AppConstants.Bounds.TIME_HH_MM_LEN),
                        "${first.matakuliah} / ${second.matakuliah}"
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = UserMutationRequest(
                nama = cleanName,
                status = status.uppercase(),
                jadwalIds = jadwalIds,
                username = customUsername.trim().takeIf { it.isNotBlank() },
                password = customPassword.takeIf { it.isNotBlank() },
                dynamicFields = ValidationHelpers.buildDeskripsiDynamicFields(deskripsi)
            )
            if (userId > 0) {
                when (val res = userRepository.updateUser(userId, req)) {
                    is ApiResult.Success -> {
                        _uiState.update {
                            it.copy(isLoading = false, successMessage = UiText.StringResource(R.string.msg_user_updated))
                        }
                        loadUsers()
                        onCreatedOrUpdated()
                    }
                    is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            } else {
                when (val res = userRepository.createUser(req)) {
                    is ApiResult.Success -> {
                        val creds = listOfNotNull(res.data.generatedCredentials)
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                successMessage = UiText.StringResource(R.string.msg_user_created_fmt, res.data.user.nama),
                                oneTimeCredentials = creds
                            )
                        }
                        loadUsers()
                        if (creds.isEmpty()) onCreatedOrUpdated()
                    }
                    is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun deleteUser(userId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = userRepository.deleteUser(userId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, successMessage = UiText.StringResource(R.string.msg_user_deleted))
                    }
                    loadUsers()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun importCsv(payload: PickedFilePayload) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = userRepository.importCsv(payload)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = res.data.message,
                            oneTimeCredentials = res.data.credentials
                        )
                    }
                    loadUsers()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun dismissCredentials() {
        _uiState.update { it.copy(oneTimeCredentials = emptyList()) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
