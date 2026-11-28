package com.example.presenmuh.ui.view.asisten

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import com.example.presenmuh.ui.viewmodel.ChecklistStudentRow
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
            FloatingActionButton(onClick = { onNavigateToForm(jadwalId, 0) }) {
                Icon(Icons.Filled.Add, contentDescription = "Buka Presensi")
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
                placeholder = "Cari tanggal (YYYY-MM-DD) atau pertemuan..."
            )
            ErrorBanner(state.errorMessage)

            if (state.isLoading) {
                LoadingBox()
            } else if (state.sessions.isEmpty()) {
                EmptyStateView("Belum ada sesi presensi tercatat.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.sessions, key = { it.id }) { s ->
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToForm(jadwalId, s.id) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Pertemuan ${s.pertemuanKe} • ${s.tanggal}", fontWeight = FontWeight.Bold)
                                    Text("Jam Masuk: ${s.jamMasuk.take(5)} WIB", style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        "H: ${s.hadirCount} | I: ${s.izinCount} | S: ${s.sakitCount} | A: ${s.alpaCount}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (!s.catatanKegiatan.isNullOrBlank()) {
                                        Text(s.catatanKegiatan, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Row {
                                    IconButton(onClick = { onNavigateToForm(jadwalId, s.id) }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Detail / Koreksi")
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

    deleteTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Hapus Sesi Presensi",
            message = "Hapus sesi Pertemuan ${target.pertemuanKe} (${target.tanggal})? Perhitungan gaji asisten akan otomatis disesuaikan.",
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
    var catatan by remember { mutableStateOf("") }
    var selectedMateriIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var checklist by remember { mutableStateOf<List<ChecklistStudentRow>>(emptyList()) }
    var dynamicFields by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }

    val attendanceOptions = listOf("HADIR", "IZIN", "SAKIT", "ALPA")

    LaunchedEffect(jadwalId, presensiId) {
        viewModel.clearError()
        viewModel.loadForm(jadwalId, presensiId)
    }

    LaunchedEffect(state.defaultTanggal, state.defaultJamMasuk, state.checklist) {
        if (state.defaultTanggal.isNotEmpty()) {
            pertemuanKe = state.defaultPertemuanKe.toString()
            tanggal = state.defaultTanggal
            jamMasuk = state.defaultJamMasuk
            catatan = state.defaultCatatan
            selectedMateriIds = state.defaultMateriIds
            checklist = state.checklist
            dynamicFields = state.defaultDynamicFields
        }
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = if (isEdit) "Koreksi Presensi" else "Buka Presensi Baru",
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

            if (state.isLoading && checklist.isEmpty()) {
                LoadingBox()
            } else {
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

                OutlinedTextField(
                    value = jamMasuk,
                    onValueChange = { jamMasuk = it },
                    label = { Text("Jam Masuk WIB (HH:MM)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = { Text("Catatan Kegiatan Perkuliahan") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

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

                HorizontalDivider()
                Text(
                    text = "Checklist Kehadiran Siswa AKTIF (${checklist.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                if (checklist.isEmpty()) {
                    Text(
                        "Belum ada siswa berstatus AKTIF pada kelas ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    checklist.forEachIndexed { index, row ->
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${row.namaSiswa} (${row.nimSiswa})", fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    attendanceOptions.forEach { opt ->
                                        FilterChip(
                                            selected = row.status == opt,
                                            onClick = {
                                                val updated = checklist.toMutableList()
                                                updated[index] = row.copy(status = opt)
                                                checklist = updated
                                            },
                                            label = { Text(opt, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = row.keterangan,
                                    onValueChange = { ket ->
                                        val updated = checklist.toMutableList()
                                        updated[index] = row.copy(keterangan = ket)
                                        checklist = updated
                                    },
                                    label = { Text("Keterangan (opsional)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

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
                            catatan = catatan,
                            selectedMateriIds = selectedMateriIds,
                            checklist = checklist,
                            dynamicFields = dynamicFields.toDynamicFieldsMap(),
                            onSaved = onNavigateBack
                        )
                    },
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(if (isEdit) "Simpan Koreksi Presensi" else "Simpan Sesi Presensi")
                }
            }
        }
    }
}
