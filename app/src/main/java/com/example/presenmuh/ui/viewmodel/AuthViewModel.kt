package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.SessionManager
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.AuthRepository
import com.example.presenmuh.ui.common.UiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: UiText? = null,
    val authenticatedRole: String? = null,
    val serverBaseUrl: String = ""
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(
            authenticatedRole = null,
            serverBaseUrl = sessionManager.getBaseUrl()
        )
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val isLoggedIn: StateFlow<Boolean> = sessionManager.isLoggedIn

    init {
        viewModelScope.launch {
            sessionManager.isLoggedIn.collect { loggedIn ->
                if (!loggedIn) {
                    _uiState.update { it.copy(authenticatedRole = null) }
                }
            }
        }
    }

    fun consumeAuthenticatedRole() {
        _uiState.update { it.copy(authenticatedRole = null) }
    }

    fun currentRole(): String = sessionManager.getRole()
    fun currentNama(): String = sessionManager.getNama()
    fun currentStatus(): String? = sessionManager.getStatus()

    fun updateServerBaseUrl(url: String) {
        val clean = url.trim()
        if (clean.startsWith(AppConstants.Network.SCHEME_HTTP) ||
            clean.startsWith(AppConstants.Network.SCHEME_HTTPS)
        ) {
            sessionManager.setBaseUrl(clean)
            _uiState.update { it.copy(serverBaseUrl = sessionManager.getBaseUrl(), errorMessage = null) }
        } else {
            _uiState.update { it.copy(errorMessage = UiText.StringResource(R.string.err_server_url_scheme)) }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = UiText.StringResource(R.string.err_login_empty)) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = authRepository.login(username, password)) {
                is ApiResult.Success -> {
                    val role = res.data.user.role
                    if (SessionManager.isSupportedRole(role)) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                authenticatedRole = role,
                                errorMessage = null
                            )
                        }
                    } else {
                        sessionManager.clearSession()
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                authenticatedRole = null,
                                errorMessage = UiText.StringResource(R.string.err_role_unsupported_fmt, role)
                            )
                        }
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
