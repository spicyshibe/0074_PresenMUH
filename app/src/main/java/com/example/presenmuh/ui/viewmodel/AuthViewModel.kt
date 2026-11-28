package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.data.local.SessionManager
import com.example.presenmuh.data.model.RegisterRequest
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val authenticatedRole: String? = null,
    val serverBaseUrl: String = ""
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(
            authenticatedRole = if (sessionManager.isLoggedIn.value) sessionManager.getRole() else null,
            serverBaseUrl = sessionManager.getBaseUrl()
        )
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val isLoggedIn: StateFlow<Boolean> = sessionManager.isLoggedIn

    fun currentRole(): String = sessionManager.getRole()
    fun currentNama(): String = sessionManager.getNama()
    fun currentNomorInduk(): String = sessionManager.getNomorInduk()

    fun updateServerBaseUrl(url: String) {
        val clean = url.trim()
        if (clean.startsWith("http://") || clean.startsWith("https://")) {
            sessionManager.setBaseUrl(clean)
            _uiState.update { it.copy(serverBaseUrl = sessionManager.getBaseUrl(), errorMessage = null) }
        } else {
            _uiState.update { it.copy(errorMessage = "URL server harus diawali http:// atau https://") }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Username dan password wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = authRepository.login(username, password)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            authenticatedRole = res.data.user.role,
                            errorMessage = null
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun register(
        username: String,
        password: String,
        nama: String,
        role: String,
        nomorInduk: String,
        email: String,
        noHp: String
    ) {
        if (username.isBlank() || password.length < 6 || nama.isBlank() || nomorInduk.isBlank() || email.isBlank() || noHp.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Semua field wajib diisi dan password minimal 6 karakter.")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = RegisterRequest(
                username = username.trim(),
                password = password,
                nama = nama.trim(),
                role = role,
                nomorInduk = nomorInduk.trim(),
                email = email.trim(),
                noHp = noHp.trim()
            )
            when (val res = authRepository.register(req)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            authenticatedRole = res.data.user.role,
                            errorMessage = null
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.logout()
            _uiState.update { it.copy(isLoading = false, authenticatedRole = null) }
            onComplete()
        }
    }
}
