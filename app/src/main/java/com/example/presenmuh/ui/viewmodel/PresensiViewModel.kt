package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.data.model.PresensiDto
import com.example.presenmuh.data.model.PresensiRequest
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.PresensiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class PresensiUiState(
    val sessions: List<PresensiDto> = emptyList(),
    val selectedSession: PresensiDto? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class PresensiViewModel(
    private val presensiRepository: PresensiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PresensiUiState())
    val uiState: StateFlow<PresensiUiState> = _uiState.asStateFlow()

    fun currentWibTimeHhMm(): String {
        val fmt = SimpleDateFormat("HH:mm", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
        }
        return fmt.format(Date())
    }

    fun loadHistory(jadwalId: Int, query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, searchQuery = query) }
            val jadwalFilter = jadwalId.takeIf { it > 0 }
            when (val res = presensiRepository.listPresensi(jadwalId = jadwalFilter, query = query)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, sessions = res.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun loadDetail(presensiId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, selectedSession = null) }
            when (val res = presensiRepository.getPresensiDetail(presensiId)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, selectedSession = res.data)
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = res.message)
                }
            }
        }
    }

    fun updateSession(
        presensiId: Int,
        statusKehadiran: String,
        jamMasuk: String,
        jamKeluar: String,
        deskripsi: String,
        onSaved: () -> Unit
    ) {
        val cleanMasuk = jamMasuk.trim()
        val cleanKeluar = jamKeluar.trim()
        val minJamMulai = _uiState.value.selectedSession?.jadwalJamMulai?.take(5)

        if (statusKehadiran == "HADIR" && cleanMasuk.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Jam masuk wajib diisi untuk status HADIR.") }
            return
        }
        if (cleanMasuk.isNotBlank() && !minJamMulai.isNullOrBlank() && cleanMasuk < minJamMulai) {
            _uiState.update {
                it.copy(errorMessage = "Jam masuk tidak boleh kurang dari jam mulai sesi ($minJamMulai WIB).")
            }
            return
        }
        if (cleanMasuk.isNotBlank() && cleanKeluar.isNotBlank() && cleanKeluar <= cleanMasuk) {
            _uiState.update { it.copy(errorMessage = "Jam keluar harus lebih besar dari jam masuk.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = PresensiRequest(
                statusKehadiran = statusKehadiran,
                jamMasuk = cleanMasuk.takeIf { it.isNotEmpty() },
                jamKeluar = cleanKeluar.takeIf { it.isNotEmpty() },
                catatanKegiatan = deskripsi.trim().takeIf { it.isNotEmpty() }
            )
            when (val res = presensiRepository.updatePresensi(presensiId, req)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    onSaved()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun resetSession(presensiId: Int, jadwalId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = presensiRepository.resetPresensi(presensiId)) {
                is ApiResult.Success -> loadHistory(jadwalId)
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
