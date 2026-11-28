package com.example.presenmuh.ui.viewmodel

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.data.local.FileExportManager
import com.example.presenmuh.data.local.LocalReportFile
import com.example.presenmuh.data.model.RekapGajiDto
import com.example.presenmuh.data.model.RekapKehadiranDto
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.RekapRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RekapUiState(
    val attendanceRecap: List<RekapKehadiranDto> = emptyList(),
    val payrollRecap: List<RekapGajiDto> = emptyList(),
    val savedFiles: List<LocalReportFile> = emptyList(),
    val previewFileText: String? = null,
    val previewFileName: String? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class RekapViewModel(
    private val rekapRepository: RekapRepository,
    private val fileExportManager: FileExportManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(RekapUiState())
    val uiState: StateFlow<RekapUiState> = _uiState.asStateFlow()

    fun formatIdr(amount: Long): String = fileExportManager.formatIdr(amount)

    fun loadAll(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, searchQuery = query) }
            val attRes = rekapRepository.getRekapKehadiran()
            val payRes = rekapRepository.getRekapGaji(query = query)
            val files = fileExportManager.listSavedReports()

            _uiState.update {
                it.copy(
                    isLoading = false,
                    attendanceRecap = if (attRes is ApiResult.Success) attRes.data else emptyList(),
                    payrollRecap = if (payRes is ApiResult.Success) payRes.data else emptyList(),
                    savedFiles = files,
                    errorMessage = (attRes as? ApiResult.Error)?.message ?: (payRes as? ApiResult.Error)?.message
                )
            }
        }
    }

    fun togglePaymentStatus(item: RekapGajiDto) {
        val next = if (item.statusPembayaran == "SUDAH_DIBAYAR") "BELUM_DIBAYAR" else "SUDAH_DIBAYAR"
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = rekapRepository.updatePaymentStatus(item.id, next)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(infoMessage = "Status pembayaran diperbarui ke $next.") }
                    loadAll()
                }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun exportAttendance(asPdf: Boolean) {
        val records = _uiState.value.attendanceRecap
        if (records.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Tidak ada data rekap kehadiran untuk diekspor.") }
            return
        }
        val file = if (asPdf) fileExportManager.exportAttendancePdf(records) else fileExportManager.exportAttendanceCsv(records)
        _uiState.update {
            it.copy(
                savedFiles = fileExportManager.listSavedReports(),
                infoMessage = "Berhasil disimpan ke ${file.name}"
            )
        }
    }

    fun exportPayroll(asPdf: Boolean) {
        val records = _uiState.value.payrollRecap
        if (records.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Tidak ada data rekap gaji untuk diekspor.") }
            return
        }
        val file = if (asPdf) fileExportManager.exportPayrollPdf(records) else fileExportManager.exportPayrollCsv(records)
        _uiState.update {
            it.copy(
                savedFiles = fileExportManager.listSavedReports(),
                infoMessage = "Berhasil disimpan ke ${file.name}"
            )
        }
    }

    fun previewLocalFile(file: LocalReportFile) {
        _uiState.update {
            it.copy(
                previewFileName = file.name,
                previewFileText = fileExportManager.readFilePreviewText(file)
            )
        }
    }

    fun dismissPreview() {
        _uiState.update { it.copy(previewFileName = null, previewFileText = null) }
    }

    fun buildOpenIntent(file: LocalReportFile): Result<Intent> = fileExportManager.openFileWithViewer(file)

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }
}
