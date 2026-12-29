package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.data.local.ValidationHelpers
import com.example.presenmuh.data.model.MatakuliahDto
import com.example.presenmuh.data.model.MatakuliahRequest
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.MatakuliahRepository
import com.example.presenmuh.ui.common.UiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MatakuliahUiState(
    val isLoading: Boolean = false,
    val list: List<MatakuliahDto> = emptyList(),
    val selected: MatakuliahDto? = null,
    val searchQuery: String = "",
    val errorMessage: UiText? = null,
    val successMessage: UiText? = null
)

class MatakuliahViewModel(
    private val matakuliahRepository: MatakuliahRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatakuliahUiState())
    val uiState: StateFlow<MatakuliahUiState> = _uiState.asStateFlow()

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadList(query)
    }

    fun loadList(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = matakuliahRepository.listMatakuliah(query)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, list = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun loadDetail(id: Int) {
        if (id <= 0) {
            _uiState.update { it.copy(selected = null, isLoading = false, errorMessage = null) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, selected = null) }
            when (val res = matakuliahRepository.getMatakuliah(id)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, selected = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun saveMatakuliah(
        id: Int,
        nama: String,
        semester: Int,
        tahunAwalStr: String,
        tahunAkhirStr: String,
        sks: Int,
        deskripsi: String,
        onSaved: () -> Unit
    ) {
        if (nama.isBlank()) {
            _uiState.update {
                it.copy(
                    errorMessage = UiText.StringResource(
                        R.string.err_matakuliah_validation_fmt,
                        AppConstants.Bounds.MIN_SEMESTER,
                        AppConstants.Bounds.MAX_SEMESTER,
                        AppConstants.Bounds.MIN_SKS,
                        AppConstants.Bounds.MAX_SKS
                    )
                )
            }
            return
        }
        if (!ValidationHelpers.isLettersAndSpacesOnly(nama)) {
            _uiState.update {
                it.copy(errorMessage = UiText.StringResource(R.string.err_matakuliah_name_letters_only))
            }
            return
        }
        val cleanStart = tahunAwalStr.trim()
        val cleanEnd = tahunAkhirStr.trim()
        if (!ValidationHelpers.isValidAcademicYearPair(cleanStart, cleanEnd)) {
            _uiState.update {
                it.copy(errorMessage = UiText.StringResource(R.string.err_matakuliah_tahun_invalid))
            }
            return
        }
        val smtValid = semester in AppConstants.Bounds.MIN_SEMESTER..AppConstants.Bounds.MAX_SEMESTER
        val sksValid = sks in AppConstants.Bounds.MIN_SKS..AppConstants.Bounds.MAX_SKS
        if (!smtValid || !sksValid) {
            _uiState.update {
                it.copy(
                    errorMessage = UiText.StringResource(
                        R.string.err_matakuliah_validation_fmt,
                        AppConstants.Bounds.MIN_SEMESTER,
                        AppConstants.Bounds.MAX_SEMESTER,
                        AppConstants.Bounds.MIN_SKS,
                        AppConstants.Bounds.MAX_SKS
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
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val tahunAjaran = "${cleanStart}${AppConstants.Format.ACADEMIC_YEAR_SEPARATOR}${cleanEnd}"
            val req = MatakuliahRequest(
                namaMatakuliah = ValidationHelpers.normalizeName(nama),
                semester = semester,
                tahunAjaran = tahunAjaran,
                sks = sks,
                dynamicFields = ValidationHelpers.buildDeskripsiDynamicFields(deskripsi)
            )
            val res = if (id > 0) {
                matakuliahRepository.updateMatakuliah(id, req)
            } else {
                matakuliahRepository.createMatakuliah(req)
            }
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, successMessage = UiText.StringResource(R.string.msg_matakuliah_saved))
                    }
                    loadList()
                    onSaved()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun deleteMatakuliah(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = matakuliahRepository.deleteMatakuliah(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, successMessage = UiText.StringResource(R.string.msg_matakuliah_deleted))
                    }
                    loadList()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun importCsv(payload: PickedFilePayload) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = matakuliahRepository.importCsv(payload)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = res.data.message) }
                    loadList()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
