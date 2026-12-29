package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.data.local.ValidationHelpers
import com.example.presenmuh.data.model.UserDto
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.ProfileRepository
import com.example.presenmuh.ui.common.UiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val user: UserDto? = null,
    val errorMessage: UiText? = null,
    val successMessage: UiText? = null
)

class ProfileViewModel(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = profileRepository.getProfile()) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, user = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun saveProfile(
        nama: String,
        telegramId: String,
        password: String,
        photo: PickedFilePayload?,
        deskripsi: String,
        onSuccess: () -> Unit
    ) {
        if (nama.isBlank()) {
            _uiState.update { it.copy(errorMessage = UiText.StringResource(R.string.err_profile_name_blank)) }
            return
        }
        if (password.isNotBlank() && password.length < AppConstants.Bounds.MIN_PASSWORD_LENGTH) {
            _uiState.update {
                it.copy(
                    errorMessage = UiText.StringResource(
                        R.string.err_profile_password_min_fmt,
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
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            when (val res = profileRepository.updateProfile(
                nama = nama,
                telegramId = telegramId,
                password = password,
                photo = photo,
                dynamicFields = ValidationHelpers.buildDeskripsiDynamicFields(deskripsi)
            )) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            user = res.data,
                            successMessage = UiText.StringResource(R.string.msg_profile_saved)
                        )
                    }
                    onSuccess()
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
