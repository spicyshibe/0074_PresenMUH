package com.example.presenmuh.ui.view.asisten

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.presenmuh.R
import com.example.presenmuh.data.model.PresensiDto
import com.example.presenmuh.ui.components.*
import com.example.presenmuh.ui.viewmodel.PresensiViewModel

@Composable
fun PresensiListScreen(
    jadwalId: Int,
    viewModel: PresensiViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToForm: (Int, Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var deleteTarget by remember { mutableStateOf<PresensiDto?>(null) }
    var showPickJadwalDialog by remember { mutableStateOf(false) }

    LaunchedEffect(jadwalId) {
        viewModel.loadHistory(jadwalId)
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = stringResource(R.string.title_presensi_list),
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (jadwalId > 0) {
                        onNavigateToForm(jadwalId, 0)
                    } else {
                        showPickJadwalDialog = true
                    }
                }
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Catat Presensi")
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
            SearchBarField(
                query = state.searchQuery,
                onQueryChange = { viewModel.loadHistory(jadwalId, query = it) },
                placeholder = "Cari matakuliah, materi, tanggal, atau status..."
            )
            ErrorBanner(state.errorMessage)

            if (state.isLoading) {
                LoadingBox()
            } else if (state.sessions.isEmpty()) {
                EmptyStateView("Belum ada catatan presensi kehadiran asisten.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.sessions, key = { it.id }) { s ->
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToForm(s.idJadwal, s.id) }
                        ) {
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
                                            text = "${s.matakuliah ?: "Jadwal"} (${s.kelas ?: "-"}) • P${s.pertemuanKe}",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        if (!s.namaAsisten.isNullOrBlank()) {
                                            Text(
                                                text = "Asisten: ${s.namaAsisten}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                    StatusBadge(s.statusKehadiran)
                                }

                                val keluarText = s.jamKeluar?.take(5)?.let { "$it WIB" } ?: "Belum Jam Keluar"
                                Text(
                                    text = "${s.tanggal.take(10)} • Masuk: ${s.jamMasuk.take(5)} WIB • Keluar: $keluarText",
                                    style = MaterialTheme.typography.bodySmall
                                )

                                if (s.materiList.isNotEmpty()) {
                                    Text(
                                        text = "Materi: ${s.materiList.joinToString(", ") { "P${it.pertemuanKe}: ${it.judulMateri}" }}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (!s.catatanKegiatan.isNullOrBlank()) {
                                    Text(
                                        text = s.catatanKegiatan,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (!s.dynamicFields.isNullOrEmpty()) {
                                    Text(
                                        text = s.dynamicFields.entries.joinToString(" • ") { "${it.key}: ${it.value}" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                    IconButton(onClick = { onNavigateToForm(s.idJadwal, s.id) }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit / Jam Keluar")
                                    }
                                    IconButton(onClick = { deleteTarget = s }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPickJadwalDialog) {
        AlertDialog(
            onDismissRequest = { showPickJadwalDialog = false },
            title = { Text("Pilih Jadwal untuk Presensi", fontWeight = FontWeight.Bold) },
            text = {
                if (state.schedules.isEmpty()) {
                    Text("Belum ada jadwal perkuliahan. Tambahkan jadwal terlebih dahulu pada menu Jadwal.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.schedules.forEach { j ->
                            ElevatedCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showPickJadwalDialog = false
                                        onNavigateToForm(j.id, 0)
                                    }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("${j.matakuliah} (${j.kelas})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    Text("${j.hari}, ${j.jamMulai.take(5)}-${j.jamSelesai.take(5)} • ${j.ruangan}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPickJadwalDialog = false }) {
                    Text("Tutup")
                }
            }
        )
    }

    deleteTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Hapus Catatan Presensi",
            message = "Hapus catatan Pertemuan ${target.pertemuanKe} (${target.tanggal.take(10)})? Perhitungan gaji asisten akan otomatis diperbarui.",
            onConfirm = {
                viewModel.deleteSession(target.id, jadwalId)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PresensiFormScreen(
    jadwalId: Int,
    presensiId: Int,
    viewModel: PresensiViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val isEdit = presensiId > 0

    var pertemuanKe by remember { mutableStateOf("1") }
    var tanggal by remember { mutableStateOf("") }
    var jamMasuk by remember { mutableStateOf("") }
    var jamKeluar by remember { mutableStateOf("") }
    var statusKehadiran by remember { mutableStateOf("HADIR") }
    var catatan by remember { mutableStateOf("") }
    var selectedMateriIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var dynamicFields by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }

    val attendanceOptions = listOf("HADIR", "IZIN", "SAKIT")

    LaunchedEffect(jadwalId, presensiId) {
        viewModel.clearError()
        viewModel.loadForm(jadwalId, presensiId)
    }

    LaunchedEffect(
        state.defaultTanggal,
        state.defaultJamMasuk,
        state.defaultJamKeluar,
        state.defaultStatus,
        state.defaultPertemuanKe
    ) {
        if (state.defaultTanggal.isNotEmpty()) {
            pertemuanKe = state.defaultPertemuanKe.toString()
            tanggal = state.defaultTanggal
            jamMasuk = state.defaultJamMasuk
            jamKeluar = state.defaultJamKeluar
            statusKehadiran = state.defaultStatus
            catatan = state.defaultCatatan
            selectedMateriIds = state.defaultMateriIds
            dynamicFields = state.defaultDynamicFields
        }
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = if (isEdit) "Perbarui Presensi Asisten" else "Catat Presensi Asisten",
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

            state.selectedJadwal?.let { j ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("${j.matakuliah} (${j.kelas})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text("${j.hari}, ${j.jamMulai.take(5)}-${j.jamSelesai.take(5)} • ${j.ruangan}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            if (state.isLoading && tanggal.isEmpty()) {
                LoadingBox()
            } else {
                Text("Status Kehadiran Asisten:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    attendanceOptions.forEach { opt ->
                        FilterChip(
                            selected = statusKehadiran == opt,
                            onClick = { statusKehadiran = opt },
                            label = { Text(opt) }
                        )
                    }
                }
                Text(
                    text = "Hanya status HADIR yang dihitung dalam honorarium 8 pertemuan.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = pertemuanKe,
                        onValueChange = { pertemuanKe = it },
                        label = { Text("Pertemuan Ke-") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tanggal,
                        onValueChange = { tanggal = it },
                        label = { Text("Tanggal (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = jamMasuk,
                        onValueChange = { jamMasuk = it },
                        label = { Text("Jam Masuk WIB (HH:MM)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = jamKeluar,
                        onValueChange = { jamKeluar = it },
                        label = { Text("Jam Keluar WIB (opsional)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedButton(
                    onClick = { jamKeluar = viewModel.currentWibTimeHhMm() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.AccessTime, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Isi Jam Keluar Sekarang (WIB)")
                }

                if (state.availableMateri.isNotEmpty()) {
                    Text("Materi yang Diajarkan (0..N):", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.availableMateri.forEach { m ->
                            val isSelected = m.id in selectedMateriIds
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedMateriIds = if (isSelected) selectedMateriIds - m.id else selectedMateriIds + m.id
                                },
                                label = { Text("P${m.pertemuanKe}: ${m.judulMateri}") }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = { Text("Berita Acara / Catatan Kegiatan Mengajar") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                DynamicFieldsEditor(fields = dynamicFields, onFieldsChange = { dynamicFields = it })

                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        viewModel.saveSession(
                            presensiId = if (isEdit) presensiId else null,
                            jadwalId = jadwalId,
                            pertemuanKeText = pertemuanKe,
                            tanggal = tanggal,
                            jamMasuk = jamMasuk,
                            jamKeluar = jamKeluar,
                            statusKehadiran = statusKehadiran,
                            catatan = catatan,
                            selectedMateriIds = selectedMateriIds,
                            dynamicFields = dynamicFields.toDynamicFieldsMap(),
                            onSaved = onNavigateBack
                        )
                    },
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(if (isEdit) "Simpan Perubahan Presensi" else "Simpan Presensi Asisten")
                }
            }
        }
    }
}
