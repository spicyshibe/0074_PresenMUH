package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.data.model.MatakuliahDto
import com.example.presenmuh.data.model.MatakuliahRequest
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.MatakuliahRepository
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
    val errorMessage: String? = null,
    val successMessage: String? = null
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
        semesterStr: String,
        tahunAjaran: String,
        sksStr: String,
        dynamicFields: Map<String, String>?,
        onSaved: () -> Unit
    ) {
        val smt = semesterStr.toIntOrNull()
        val sks = sksStr.toIntOrNull()
        if (nama.isBlank() || tahunAjaran.isBlank() || smt == null || smt !in 1..14 || sks == null || sks !in 1..6) {
            _uiState.update {
                it.copy(errorMessage = "Matakuliah & Tahun Ajaran wajib diisi, SMT (1..14), SKS (1..6).")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = MatakuliahRequest(
                namaMatakuliah = nama.trim(),
                semester = smt,
                tahunAjaran = tahunAjaran.trim(),
                sks = sks,
                dynamicFields = dynamicFields
            )
            val res = if (id > 0) {
                matakuliahRepository.updateMatakuliah(id, req)
            } else {
                matakuliahRepository.createMatakuliah(req)
            }
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Data matakuliah disimpan.") }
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
                    _uiState.update { it.copy(isLoading = false, successMessage = "Matakuliah dihapus.") }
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
