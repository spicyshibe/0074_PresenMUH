package com.example.presenmuh.ui.view.rekap

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.text.input.KeyboardType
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
    onNavigateBack: () -> Unit,
    onNavigateToGajiForm: (Int) -> Unit
) {
    RekapDashboardContent(
        title = stringResource(R.string.title_admin_rekap),
        isAdmin = true,
        viewModel = viewModel,
        onNavigateBack = onNavigateBack,
        onNavigateToGajiForm = onNavigateToGajiForm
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
        onNavigateBack = onNavigateBack,
        onNavigateToGajiForm = {}
    )
}

@Composable
private fun RekapDashboardContent(
    title: String,
    isAdmin: Boolean,
    viewModel: RekapViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToGajiForm: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(if (isAdmin) 0 else 1) }
    var exportTarget by remember { mutableStateOf<ExportTarget?>(null) }
    var deleteTarget by remember { mutableStateOf<RekapGajiDto?>(null) }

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
        },
        floatingActionButton = {
            if (isAdmin && selectedTab == 1) {
                FloatingActionButton(onClick = { onNavigateToGajiForm(0) }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah / Sinkron Slip Gaji")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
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
                        searchQuery = state.searchQuery,
                        onSearchChange = { viewModel.loadAll(it) },
                        onExportClick = { exportTarget = ExportTarget.ATTENDANCE }
                    )
                    1 -> PayrollRecapTab(
                        items = state.payrollRecap,
                        searchQuery = state.searchQuery,
                        isAdmin = isAdmin,
                        formatIdr = viewModel::formatIdr,
                        onSearchChange = { viewModel.loadAll(it) },
                        onTogglePayment = viewModel::togglePaymentStatus,
                        onEditPayroll = { onNavigateToGajiForm(it.id) },
                        onDeletePayroll = { deleteTarget = it },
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

    deleteTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Hapus Slip Gaji",
            message = "Hapus entri gaji ${target.namaAsisten} untuk ${target.matakuliah} (${target.kelas})?",
            onConfirm = {
                viewModel.deletePayroll(target.id)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RekapGajiFormScreen(
    gajiId: Int,
    viewModel: RekapViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val isEdit = gajiId > 0

    var selectedJadwalId by remember { mutableStateOf<Int?>(null) }
    var jadwalMenuExpanded by remember { mutableStateOf(false) }
    var periode by remember { mutableStateOf("Semester Ganjil 2026") }
    var bonus by remember { mutableStateOf("0") }
    var potongan by remember { mutableStateOf("0") }
    var statusPembayaran by remember { mutableStateOf("BELUM_DIBAYAR") }
    var catatan by remember { mutableStateOf("") }
    var dynamicFields by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }

    val statusOptions = listOf("BELUM_DIBAYAR", "SUDAH_DIBAYAR")

    LaunchedEffect(gajiId) {
        viewModel.clearMessages()
        viewModel.loadPayrollForm(gajiId)
    }

    LaunchedEffect(state.selectedPayroll, state.schedules) {
        val g = state.selectedPayroll
        if (isEdit && g != null && g.id == gajiId) {
            selectedJadwalId = g.idJadwal
            periode = g.periode
            bonus = g.bonus.toString()
            potongan = g.potongan.toString()
            statusPembayaran = g.statusPembayaran
            catatan = g.catatan ?: ""
            dynamicFields = g.dynamicFields?.entries?.map { it.key to it.value } ?: emptyList()
        } else if (!isEdit && selectedJadwalId == null && state.schedules.isNotEmpty()) {
            selectedJadwalId = state.schedules.first().id
        }
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = stringResource(R.string.title_rekap_gaji_form),
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ErrorBanner(state.errorMessage)

            if (isEdit && state.selectedPayroll != null) {
                val g = state.selectedPayroll!!
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${g.namaAsisten} (${g.nimAsisten})", fontWeight = FontWeight.Bold)
                        Text("${g.matakuliah} (${g.kelas})", style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Kehadiran Hadir dihitung otomatis: ${g.jumlahHadir}/8 x ${viewModel.formatIdr(g.tarifPerPertemuan)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            } else {
                val chosenJadwal = state.schedules.find { it.id == selectedJadwalId }
                ExposedDropdownMenuBox(
                    expanded = jadwalMenuExpanded,
                    onExpandedChange = { jadwalMenuExpanded = !jadwalMenuExpanded }
                ) {
                    OutlinedTextField(
                        value = chosenJadwal?.let { "${it.matakuliah} (${it.kelas}) - ${it.namaAsisten ?: "-"}" }
                            ?: "Pilih Jadwal & Asisten",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Jadwal & Asisten") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jadwalMenuExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = jadwalMenuExpanded,
                        onDismissRequest = { jadwalMenuExpanded = false }
                    ) {
                        state.schedules.forEach { j ->
                            DropdownMenuItem(
                                text = { Text("${j.matakuliah} (${j.kelas}) • ${j.namaAsisten ?: "-"}") },
                                onClick = {
                                    selectedJadwalId = j.id
                                    jadwalMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = periode,
                onValueChange = { periode = it },
                label = { Text("Periode Penggajian") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = bonus,
                    onValueChange = { bonus = it },
                    label = { Text("Bonus (IDR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = potongan,
                    onValueChange = { potongan = it },
                    label = { Text("Potongan (IDR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Status Pembayaran:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                statusOptions.forEach { opt ->
                    FilterChip(
                        selected = statusPembayaran == opt,
                        onClick = { statusPembayaran = opt },
                        label = { Text(opt) }
                    )
                }
            }

            OutlinedTextField(
                value = catatan,
                onValueChange = { catatan = it },
                label = { Text("Catatan Slip Gaji (opsional)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            DynamicFieldsEditor(fields = dynamicFields, onFieldsChange = { dynamicFields = it })

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    viewModel.savePayroll(
                        gajiId = if (isEdit) gajiId else null,
                        jadwalId = selectedJadwalId,
                        periode = periode,
                        bonusText = bonus,
                        potonganText = potongan,
                        statusPembayaran = statusPembayaran,
                        catatan = catatan,
                        dynamicFields = dynamicFields.toDynamicFieldsMap(),
                        onSaved = onNavigateBack
                    )
                },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(if (isEdit) "Simpan & Hitung Ulang Gaji" else "Buat / Sinkron Slip Gaji")
            }
        }
    }
}

@Composable
private fun AttendanceRecapTab(
    items: List<RekapKehadiranDto>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onExportClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SearchBarField(
            query = searchQuery,
            onQueryChange = onSearchChange,
            placeholder = "Cari asisten, NIM, matakuliah, atau kelas..."
        )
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
            EmptyStateView("Belum ada data rekap kehadiran asisten.")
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
                text = "${jadwal.namaAsisten} (${jadwal.nimAsisten})",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = "${jadwal.matakuliah} (${jadwal.kelas}) • ${jadwal.hari}, ${jadwal.jamMulai.take(5)}-${jadwal.jamSelesai.take(5)} • ${jadwal.ruangan}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Hadir: ${jadwal.totalHadir} | Izin: ${jadwal.totalIzin} | Sakit: ${jadwal.totalSakit} • Dibayar: ${jadwal.pertemuanDibayar}/${jadwal.targetPertemuan}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            if (jadwal.riwayatPresensi.isEmpty()) {
                Text(
                    text = "Belum ada catatan kehadiran asisten pada jadwal ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                jadwal.riwayatPresensi.forEach { log ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val jam = "${log.jamMasuk?.take(5) ?: "-"} - ${log.jamKeluar?.take(5) ?: "..."} WIB"
                            Text(
                                text = "P${log.pertemuanKe} • ${log.tanggal.take(10)} ($jam)",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                            if (log.materiTitles.isNotBlank()) {
                                Text(
                                    text = "Materi: ${log.materiTitles}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        StatusBadge(log.statusKehadiran)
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
    onEditPayroll: (RekapGajiDto) -> Unit,
    onDeletePayroll: (RekapGajiDto) -> Unit,
    onExportClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SearchBarField(
            query = searchQuery,
            onQueryChange = onSearchChange,
            placeholder = "Cari asisten, matakuliah, periode, atau status..."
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
                        onTogglePayment = { onTogglePayment(gaji) },
                        onEdit = { onEditPayroll(gaji) },
                        onDelete = { onDeletePayroll(gaji) }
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
    onTogglePayment: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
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
                text = "Periode: ${gaji.periode} • Hadir dihitung: ${gaji.jumlahHadir}/${gaji.targetPertemuan} (HADIR riil: ${gaji.rawHadirCount})",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Tarif: ${formatIdr(gaji.tarifPerPertemuan)} | Bonus: ${formatIdr(gaji.bonus)} | Potongan: ${formatIdr(gaji.potongan)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Total Honor: ${formatIdr(gaji.totalGaji)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (!gaji.catatan.isNullOrBlank()) {
                Text(
                    text = "Catatan: ${gaji.catatan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!gaji.dynamicFields.isNullOrEmpty()) {
                Text(
                    text = gaji.dynamicFields.entries.joinToString(" • ") { "${it.key}: ${it.value}" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            if (isAdmin) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onTogglePayment,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Payments, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (gaji.statusPembayaran == "SUDAH_DIBAYAR") {
                                "Set Belum Bayar"
                            } else {
                                "Set Sudah Bayar"
                            }
                        )
                    }
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit Slip Gaji")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = "Hapus Slip Gaji", tint = MaterialTheme.colorScheme.error)
                    }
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
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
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
