package com.example.presenmuh.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.R
import com.example.presenmuh.data.local.FileExportManager
import com.example.presenmuh.data.local.LocalReportFile
import com.example.presenmuh.data.local.PeriodDefaults
import com.example.presenmuh.data.model.RekapArsipDto
import com.example.presenmuh.data.model.RekapGajiRowDto
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.RekapRepository
import com.example.presenmuh.ui.common.UiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RekapGajiUiState(
    val isLoading: Boolean = false,
    val bulanAwal: String = PeriodDefaults.defaultMonthRange().first,
    val bulanAkhir: String = PeriodDefaults.defaultMonthRange().second,
    val searchQuery: String = "",
    val rows: List<RekapGajiRowDto> = emptyList(),
    val grandTotal: Long = 0L,
    val arsipList: List<RekapArsipDto> = emptyList(),
    val errorMessage: UiText? = null,
    val successMessage: UiText? = null,
    val lastExportedFile: LocalReportFile? = null
)

class RekapViewModel(
    private val rekapRepository: RekapRepository,
    private val fileExportManager: FileExportManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PeriodDefaults.defaultMonthRange().let { (awal, akhir) ->
            RekapGajiUiState(bulanAwal = awal, bulanAkhir = akhir)
        }
    )
    val uiState: StateFlow<RekapGajiUiState> = _uiState.asStateFlow()

    fun formatRupiah(amount: Long): String = fileExportManager.formatRupiah(amount)

    fun setMonthRange(bulanAwal: String, bulanAkhir: String) {
        _uiState.update { it.copy(bulanAwal = bulanAwal, bulanAkhir = bulanAkhir) }
        loadRekap(bulanAwal, bulanAkhir, _uiState.value.searchQuery)
    }

    fun resetDefaultRange() {
        val (awal, akhir) = PeriodDefaults.defaultMonthRange()
        setMonthRange(awal, akhir)
    }

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadRekap(_uiState.value.bulanAwal, _uiState.value.bulanAkhir, query)
    }

    fun loadRekap(
        bulanAwal: String = _uiState.value.bulanAwal,
        bulanAkhir: String = _uiState.value.bulanAkhir,
        query: String = _uiState.value.searchQuery
    ) {
        if (bulanAkhir < bulanAwal) {
            _uiState.update { it.copy(errorMessage = UiText.StringResource(R.string.err_rekap_range)) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = rekapRepository.getRekapGaji(bulanAwal, bulanAkhir, query)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            rows = res.data.rows,
                            grandTotal = res.data.meta.grandTotalGaji
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun loadArsip() {
        viewModelScope.launch {
            when (val res = rekapRepository.listArsip()) {
                is ApiResult.Success -> _uiState.update { it.copy(arsipList = res.data) }
                is ApiResult.Error -> _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    fun deleteArsip(id: Int) {
        viewModelScope.launch {
            when (val res = rekapRepository.deleteArsip(id)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(successMessage = UiText.StringResource(R.string.msg_arsip_deleted)) }
                    loadArsip()
                }
                is ApiResult.Error -> _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    fun cetakAndExport(asPdf: Boolean, onExported: (LocalReportFile) -> Unit) {
        val state = _uiState.value
        if (state.rows.isEmpty()) {
            _uiState.update { it.copy(errorMessage = UiText.StringResource(R.string.err_rekap_empty_export)) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            // Archive print snapshot to backend first (FR-44)
            when (val archRes = rekapRepository.cetakRekapGaji(state.bulanAwal, state.bulanAkhir, state.searchQuery)) {
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = archRes.message) }
                    return@launch
                }
                is ApiResult.Success -> Unit
            }

            runCatching {
                if (asPdf) {
                    fileExportManager.exportPayrollPdf(state.rows, state.bulanAwal, state.bulanAkhir)
                } else {
                    fileExportManager.exportPayrollCsv(state.rows, state.bulanAwal, state.bulanAkhir)
                }
            }.onSuccess { file ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        lastExportedFile = file,
                        successMessage = UiText.StringResource(R.string.msg_export_saved_fmt, file.name)
                    )
                }
                loadArsip()
                onExported(file)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = UiText.StringResource(
                            R.string.err_export_failed_fmt,
                            err.message.orEmpty()
                        )
                    )
                }
            }
        }
    }

    fun buildOpenIntent(file: LocalReportFile) = fileExportManager.openFileWithViewer(file)

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
