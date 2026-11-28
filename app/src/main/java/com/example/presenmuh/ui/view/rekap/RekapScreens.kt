package com.example.presenmuh.ui.view.rekap

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.presenmuh.R
import com.example.presenmuh.data.local.LocalReportFile
import com.example.presenmuh.data.model.RekapGajiDto
import com.example.presenmuh.data.model.RekapKehadiranDto
import com.example.presenmuh.ui.components.*
import com.example.presenmuh.ui.theme.BadgeInfoBg
import com.example.presenmuh.ui.theme.BadgeInfoText
import com.example.presenmuh.ui.viewmodel.RekapViewModel

private enum class ExportTarget {
    ATTENDANCE,
    PAYROLL
}

@Composable
fun AdminRekapScreen(
    viewModel: RekapViewModel,
    onNavigateBack: () -> Unit
) {
    RekapDashboardContent(
        title = stringResource(R.string.title_admin_rekap),
        isAdmin = true,
        viewModel = viewModel,
        onNavigateBack = onNavigateBack
    )
}

@Composable
fun AsistenGajiScreen(
    viewModel: RekapViewModel,
    onNavigateBack: () -> Unit
) {
    RekapDashboardContent(
        title = stringResource(R.string.title_asisten_gaji),
        isAdmin = false,
        viewModel = viewModel,
        onNavigateBack = onNavigateBack
    )
}

@Composable
private fun RekapDashboardContent(
    title: String,
    isAdmin: Boolean,
    viewModel: RekapViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(if (isAdmin) 0 else 1) }
    var exportTarget by remember { mutableStateOf<ExportTarget?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadAll()
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = title,
                canNavigateBack = true,
                navigateUp = onNavigateBack,
                actions = {
                    IconButton(onClick = { viewModel.loadAll() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Muat ulang")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Kehadiran") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Gaji 8 Pertemuan") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Berkas (${state.savedFiles.size})") }
                )
            }

            ErrorBanner(state.errorMessage)

            if (!state.infoMessage.isNullOrBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = BadgeInfoBg),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.infoMessage.orEmpty(),
                            color = BadgeInfoText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.clearMessages() }) {
                            Text("Tutup")
                        }
                    }
                }
            }

            if (state.isLoading) {
                LoadingBox()
            } else {
                when (selectedTab) {
                    0 -> AttendanceRecapTab(
                        items = state.attendanceRecap,
                        onExportClick = { exportTarget = ExportTarget.ATTENDANCE }
                    )
                    1 -> PayrollRecapTab(
                        items = state.payrollRecap,
                        searchQuery = state.searchQuery,
                        isAdmin = isAdmin,
                        formatIdr = viewModel::formatIdr,
                        onSearchChange = { viewModel.loadAll(it) },
                        onTogglePayment = viewModel::togglePaymentStatus,
                        onExportClick = { exportTarget = ExportTarget.PAYROLL }
                    )
                    else -> SavedFilesTab(
                        files = state.savedFiles,
                        onPreview = viewModel::previewLocalFile,
                        onOpenExternal = { file -> openLocalFile(context, viewModel, file) }
                    )
                }
            }
        }
    }

    exportTarget?.let { target ->
        ExportFormatDialog(
            title = if (target == ExportTarget.ATTENDANCE) "Ekspor Rekap Kehadiran" else "Ekspor Rekap Gaji",
            onExportPdf = {
                if (target == ExportTarget.ATTENDANCE) {
                    viewModel.exportAttendance(asPdf = true)
                } else {
                    viewModel.exportPayroll(asPdf = true)
                }
            },
            onExportCsv = {
                if (target == ExportTarget.ATTENDANCE) {
                    viewModel.exportAttendance(asPdf = false)
                } else {
                    viewModel.exportPayroll(asPdf = false)
                }
            },
            onDismiss = { exportTarget = null }
        )
    }

    if (state.previewFileText != null) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissPreview() },
            title = { Text(state.previewFileName ?: "Pratinjau Berkas", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = state.previewFileText.orEmpty(),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissPreview() }) {
                    Text("Tutup")
                }
            }
        )
    }
}

@Composable
private fun AttendanceRecapTab(
    items: List<RekapKehadiranDto>,
    onExportClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = onExportClick,
            enabled = items.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Download, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Ekspor Rekap Kehadiran (PDF / CSV)")
        }

        if (items.isEmpty()) {
            EmptyStateView("Belum ada data rekap kehadiran.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items, key = { it.id }) { jadwal ->
                    AttendanceRecapCard(jadwal)
                }
            }
        }
    }
}

@Composable
private fun AttendanceRecapCard(jadwal: RekapKehadiranDto) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "${jadwal.matakuliah} (${jadwal.kelas})",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = "Asisten: ${jadwal.namaAsisten} • ${jadwal.hari}, ${jadwal.jamMulai.take(5)}-${jadwal.jamSelesai.take(5)} (${jadwal.ruangan})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Pertemuan terlaksana: ${jadwal.totalPertemuanTerlaksana} / ${jadwal.targetPertemuan}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            if (jadwal.siswaSummary.isEmpty()) {
                Text(
                    text = "Belum ada mahasiswa terdaftar pada jadwal ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                jadwal.siswaSummary.forEach { siswa ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${siswa.namaSiswa} (${siswa.nimSiswa})",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "H:${siswa.totalHadir}  I:${siswa.totalIzin}  S:${siswa.totalSakit}  A:${siswa.totalAlpa}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusBadge(siswa.statusEnrollment)
                    }
                }
            }
        }
    }
}

@Composable
private fun PayrollRecapTab(
    items: List<RekapGajiDto>,
    searchQuery: String,
    isAdmin: Boolean,
    formatIdr: (Long) -> String,
    onSearchChange: (String) -> Unit,
    onTogglePayment: (RekapGajiDto) -> Unit,
    onExportClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SearchBarField(
            query = searchQuery,
            onQueryChange = onSearchChange,
            placeholder = "Cari nama asisten atau matakuliah..."
        )

        Button(
            onClick = onExportClick,
            enabled = items.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Download, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Ekspor Rekap Gaji 8 Pertemuan (PDF / CSV)")
        }

        if (items.isEmpty()) {
            EmptyStateView("Belum ada data rekap gaji asisten.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items, key = { it.id }) { gaji ->
                    PayrollRecapCard(
                        gaji = gaji,
                        isAdmin = isAdmin,
                        formatIdr = formatIdr,
                        onTogglePayment = { onTogglePayment(gaji) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PayrollRecapCard(
    gaji: RekapGajiDto,
    isAdmin: Boolean,
    formatIdr: (Long) -> String,
    onTogglePayment: () -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${gaji.matakuliah} (${gaji.kelas})",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${gaji.namaAsisten} (${gaji.nimAsisten})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(gaji.statusPembayaran)
            }

            Text(
                text = "Periode: ${gaji.periode} • Kehadiran dihitung: ${gaji.jumlahHadir}/${gaji.targetPertemuan} (Total sesi: ${gaji.rawSesiCount})",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Tarif/Pertemuan: ${formatIdr(gaji.tarifPerPertemuan)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Total Honor: ${formatIdr(gaji.totalGaji)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            if (isAdmin) {
                OutlinedButton(
                    onClick = onTogglePayment,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Payments, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (gaji.statusPembayaran == "SUDAH_DIBAYAR") {
                            "Tandai Belum Dibayar"
                        } else {
                            "Tandai Sudah Dibayar"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedFilesTab(
    files: List<LocalReportFile>,
    onPreview: (LocalReportFile) -> Unit,
    onOpenExternal: (LocalReportFile) -> Unit
) {
    if (files.isEmpty()) {
        EmptyStateView("Belum ada berkas PDF/CSV tersimpan secara lokal. Gunakan tombol Ekspor pada tab Kehadiran atau Gaji.")
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(files, key = { it.path }) { file ->
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Filled.Description,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = "${if (file.isPdf) "PDF" else "CSV"} • ${file.sizeBytes} bytes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onPreview(file) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Visibility, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Pratinjau")
                            }
                            Button(
                                onClick = { onOpenExternal(file) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.OpenInNew, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Buka")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun openLocalFile(context: Context, viewModel: RekapViewModel, file: LocalReportFile) {
    val result = viewModel.buildOpenIntent(file)
    result.onSuccess { intent ->
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(
                context,
                "Tidak ada aplikasi pembaca ${if (file.isPdf) "PDF" else "CSV"} di perangkat. Gunakan tombol Pratinjau.",
                Toast.LENGTH_LONG
            ).show()
        }
    }.onFailure { err ->
        Toast.makeText(context, err.message ?: "Gagal membuka berkas.", Toast.LENGTH_SHORT).show()
    }
}
