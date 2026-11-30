package com.example.presenmuh.ui.viewmodel

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenmuh.data.local.FileExportManager
import com.example.presenmuh.data.local.LocalReportFile
import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.data.model.RekapGajiDto
import com.example.presenmuh.data.model.RekapGajiMutationRequest
import com.example.presenmuh.data.model.RekapKehadiranDto
import com.example.presenmuh.data.repository.ApiResult
import com.example.presenmuh.data.repository.JadwalRepository
import com.example.presenmuh.data.repository.RekapRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RekapUiState(
    val attendanceRecap: List<RekapKehadiranDto> = emptyList(),
    val payrollRecap: List<RekapGajiDto> = emptyList(),
    val schedules: List<JadwalDto> = emptyList(),
    val selectedPayroll: RekapGajiDto? = null,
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
    private val jadwalRepository: JadwalRepository,
    private val fileExportManager: FileExportManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(RekapUiState())
    val uiState: StateFlow<RekapUiState> = _uiState.asStateFlow()

    fun formatIdr(amount: Long): String = fileExportManager.formatIdr(amount)

    fun loadAll(query: String = _uiState.value.searchQuery) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, searchQuery = query) }
            val attRes = rekapRepository.getRekapKehadiran(query = query)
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

    fun loadPayrollForm(gajiId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val jadwalRes = jadwalRepository.listJadwal()
            val schedulesList = (jadwalRes as? ApiResult.Success)?.data ?: emptyList()

            if (gajiId <= 0) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        schedules = schedulesList,
                        selectedPayroll = null,
                        errorMessage = (jadwalRes as? ApiResult.Error)?.message
                    )
                }
            } else {
                when (val detRes = rekapRepository.getRekapGajiById(gajiId)) {
                    is ApiResult.Success -> _uiState.update {
                        it.copy(isLoading = false, schedules = schedulesList, selectedPayroll = detRes.data)
                    }
                    is ApiResult.Error -> _uiState.update {
                        it.copy(isLoading = false, schedules = schedulesList, errorMessage = detRes.message)
                    }
                }
            }
        }
    }

    fun savePayroll(
        gajiId: Int?,
        jadwalId: Int?,
        periode: String,
        bonusText: String,
        potonganText: String,
        statusPembayaran: String,
        catatan: String,
        dynamicFields: Map<String, String>?,
        onSaved: () -> Unit
    ) {
        if ((gajiId == null || gajiId <= 0) && (jadwalId == null || jadwalId <= 0)) {
            _uiState.update { it.copy(errorMessage = "Pilih jadwal perkuliahan terlebih dahulu.") }
            return
        }
        if (periode.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Periode gaji wajib diisi.") }
            return
        }
        val bonus = bonusText.ifBlank { "0" }.toLongOrNull()
        val potongan = potonganText.ifBlank { "0" }.toLongOrNull()
        if (bonus == null || bonus < 0L || potongan == null || potongan < 0L) {
            _uiState.update { it.copy(errorMessage = "Bonus dan potongan harus bernilai angka >= 0.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val req = RekapGajiMutationRequest(
                idJadwal = if (gajiId == null || gajiId <= 0) jadwalId else null,
                periode = periode.trim(),
                bonus = bonus,
                potongan = potongan,
                statusPembayaran = statusPembayaran,
                catatan = catatan.trim().takeIf { it.isNotEmpty() },
                dynamicFields = dynamicFields
            )
            val res = if (gajiId == null || gajiId <= 0) {
                rekapRepository.createRekapGaji(req)
            } else {
                rekapRepository.updateRekapGaji(gajiId, req)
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

    fun deletePayroll(gajiId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = rekapRepository.deleteRekapGaji(gajiId)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(infoMessage = "Slip rekap gaji berhasil dihapus.") }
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
