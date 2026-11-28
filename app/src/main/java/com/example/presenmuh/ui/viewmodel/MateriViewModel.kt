package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.data.model.MateriDto
import com.example.presenmuh.data.model.MateriRequest
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.MateriRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MateriUiState(
    val topics: List<MateriDto> = emptyList(),
    val selectedTopic: MateriDto? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class MateriViewModel(private val materiRepository: MateriRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MateriUiState())
    val uiState: StateFlow<MateriUiState> = _uiState.asStateFlow()

    fun loadTopics(jadwalId: Int, query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, searchQuery = query) }
            when (val res = materiRepository.listMateri(jadwalId = jadwalId, query = query)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, topics = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun loadTopicDetail(materiId: Int) {
        if (materiId <= 0) {
            _uiState.update { it.copy(selectedTopic = null, errorMessage = null) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = materiRepository.getMateri(materiId)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, selectedTopic = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun saveTopic(
        materiId: Int?,
        jadwalId: Int,
        pertemuanKeText: String,
        judulMateri: String,
        deskripsi: String,
        dynamicFields: Map<String, String>?,
        onSaved: () -> Unit
    ) {
        val pertemuanKe = pertemuanKeText.toIntOrNull()
        if (pertemuanKe == null || pertemuanKe !in 1..8) {
            _uiState.update { it.copy(errorMessage = "Pertemuan ke- harus bernilai angka 1 sampai 8.") }
            return
        }
        if (judulMateri.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Judul materi wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = MateriRequest(
                idJadwal = jadwalId,
                pertemuanKe = pertemuanKe,
                judulMateri = judulMateri.trim(),
                deskripsi = deskripsi.trim().takeIf { it.isNotEmpty() },
                dynamicFields = dynamicFields
            )
            val res = if (materiId == null || materiId <= 0) {
                materiRepository.createMateri(req)
            } else {
                materiRepository.updateMateri(materiId, req)
            }
            when (res) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    onSaved()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun deleteTopic(materiId: Int, jadwalId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = materiRepository.deleteMateri(materiId)) {
                is ApiResult.Success -> loadTopics(jadwalId)
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
