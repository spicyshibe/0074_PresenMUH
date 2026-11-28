package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.data.model.UserDto
import com.example.presenmuh.data.model.UserMutationRequest
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UserManageUiState(
    val users: List<UserDto> = emptyList(),
    val selectedUser: UserDto? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

/**
 * ViewModel for Admin CRUDS on SISWA accounts (CRUDS 1) and ASISTEN account creation.
 */
class SiswaViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(UserManageUiState())
    val uiState: StateFlow<UserManageUiState> = _uiState.asStateFlow()

    fun loadUsers(role: String = "SISWA", query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, searchQuery = query) }
            when (val res = userRepository.listUsers(role = role, query = query)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, users = res.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun loadUserDetail(userId: Int) {
        if (userId <= 0) {
            _uiState.update { it.copy(selectedUser = null, errorMessage = null) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = userRepository.getUser(userId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, selectedUser = res.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun saveUser(
        userId: Int?,
        role: String,
        username: String,
        password: String,
        nama: String,
        nomorInduk: String,
        email: String,
        noHp: String,
        dynamicFields: Map<String, String>?,
        onSaved: () -> Unit
    ) {
        if (nama.isBlank() || nomorInduk.isBlank() || email.isBlank() || noHp.isBlank() ||
            (userId == null && (username.isBlank() || password.length < 6))
        ) {
            _uiState.update {
                it.copy(errorMessage = "Lengkapi seluruh field wajib (password min. 6 karakter untuk akun baru).")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = UserMutationRequest(
                username = if (userId == null) username.trim() else null,
                password = password.takeIf { it.isNotBlank() },
                nama = nama.trim(),
                role = role,
                nomorInduk = nomorInduk.trim(),
                email = email.trim(),
                noHp = noHp.trim(),
                dynamicFields = dynamicFields
            )
            val res = if (userId == null || userId <= 0) {
                userRepository.createUser(req)
            } else {
                userRepository.updateUser(userId, req)
            }
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Data $role tersimpan.") }
                    onSaved()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun deleteUser(userId: Int, roleToReload: String = "SISWA") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = userRepository.deleteUser(userId)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(successMessage = "Akun berhasil dihapus.") }
                    loadUsers(role = roleToReload)
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
