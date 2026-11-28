package com.example.presenmuh.ui.view.asisten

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
import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.ui.components.*
import com.example.presenmuh.ui.viewmodel.JadwalViewModel

@Composable
fun JadwalListScreen(
    viewModel: JadwalViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToForm: (Int) -> Unit,
    onNavigateToMateri: (Int) -> Unit,
    onNavigateToPresensi: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var deleteTarget by remember { mutableStateOf<JadwalDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadSchedules()
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = stringResource(R.string.title_jadwal_list),
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToForm(0) }) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah Jadwal")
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
                onQueryChange = { viewModel.loadSchedules(query = it) },
                placeholder = "Cari matakuliah, hari, kelas, atau ruang..."
            )
            ErrorBanner(state.errorMessage)

            if (state.isLoading) {
                LoadingBox()
            } else if (state.schedules.isEmpty()) {
                EmptyStateView("Belum ada jadwal perkuliahan.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.schedules, key = { it.id }) { jadwal ->
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${jadwal.matakuliah} (${jadwal.kelas})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                        Text("${jadwal.hari}, ${jadwal.jamMulai.take(5)} - ${jadwal.jamSelesai.take(5)} • ${jadwal.ruangan}", style = MaterialTheme.typography.bodySmall)
                                        Text("Asisten: ${jadwal.namaAsisten ?: "-"} • Siswa Aktif: ${jadwal.siswaAktifCount} • Sesi: ${jadwal.sesiTerlaksanaCount}/${jadwal.targetPertemuan}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    }
                                    Row {
                                        IconButton(onClick = { onNavigateToForm(jadwal.id) }) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit")
                                        }
                                        IconButton(onClick = { deleteTarget = jadwal }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { onNavigateToMateri(jadwal.id) }, modifier = Modifier.weight(1f)) {
                                        Text("Materi (1-8)")
                                    }
                                    Button(onClick = { onNavigateToPresensi(jadwal.id) }, modifier = Modifier.weight(1f)) {
                                        Text("Presensi")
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
            title = "Hapus Jadwal",
            message = "Hapus jadwal ${target.matakuliah} (${target.kelas})? Materi dan presensi terkait ikut terhapus.",
            onConfirm = {
                viewModel.deleteJadwal(target.id)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JadwalFormScreen(
    jadwalId: Int,
    isAdmin: Boolean,
    viewModel: JadwalViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val isEdit = jadwalId > 0

    var matakuliah by remember { mutableStateOf("") }
    var kelas by remember { mutableStateOf("") }
    var hari by remember { mutableStateOf("Senin") }
    var jamMulai by remember { mutableStateOf("08:00") }
    var jamSelesai by remember { mutableStateOf("10:00") }
    var ruangan by remember { mutableStateOf("") }
    var targetPertemuan by remember { mutableStateOf("8") }
    var tarif by remember { mutableStateOf("50000") }
    var selectedAsistenId by remember { mutableStateOf<Int?>(null) }
    var dynamicFields by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var hariMenu by remember { mutableStateOf(false) }
    var asistenMenu by remember { mutableStateOf(false) }

    val days = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")

    LaunchedEffect(jadwalId) {
        viewModel.clearError()
        viewModel.loadFormDependencies(jadwalId, isAdmin)
    }

    LaunchedEffect(state.selectedSchedule) {
        val j = state.selectedSchedule
        if (isEdit && j != null && j.id == jadwalId) {
            matakuliah = j.matakuliah
            kelas = j.kelas
            hari = j.hari
            jamMulai = j.jamMulai.take(5)
            jamSelesai = j.jamSelesai.take(5)
            ruangan = j.ruangan
            targetPertemuan = j.targetPertemuan.toString()
            tarif = j.tarifPerPertemuan.toString()
            selectedAsistenId = j.idAsisten
            dynamicFields = j.dynamicFields?.entries?.map { it.key to it.value } ?: emptyList()
        }
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = if (isEdit) "Edit Jadwal" else "Tambah Jadwal Perkuliahan",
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

            if (isAdmin && state.assistants.isNotEmpty()) {
                ExposedDropdownMenuBox(expanded = asistenMenu, onExpandedChange = { asistenMenu = !asistenMenu }) {
                    val chosen = state.assistants.find { it.id == selectedAsistenId }
                    OutlinedTextField(
                        value = chosen?.nama ?: "Pilih Asisten Pengampu",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Asisten Pengampu") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = asistenMenu) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = asistenMenu, onDismissRequest = { asistenMenu = false }) {
                        state.assistants.forEach { a ->
                            DropdownMenuItem(
                                text = { Text("${a.nama} (${a.nomorInduk})") },
                                onClick = {
                                    selectedAsistenId = a.id
                                    asistenMenu = false
                                }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(value = matakuliah, onValueChange = { matakuliah = it }, label = { Text("Matakuliah") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = kelas, onValueChange = { kelas = it }, label = { Text("Kelas (contoh: TI-A)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            ExposedDropdownMenuBox(expanded = hariMenu, onExpandedChange = { hariMenu = !hariMenu }) {
                OutlinedTextField(
                    value = hari,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Hari") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = hariMenu) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = hariMenu, onDismissRequest = { hariMenu = false }) {
                    days.forEach { d ->
                        DropdownMenuItem(text = { Text(d) }, onClick = { hari = d; hariMenu = false })
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = jamMulai, onValueChange = { jamMulai = it }, label = { Text("Jam Mulai (HH:MM)") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = jamSelesai, onValueChange = { jamSelesai = it }, label = { Text("Jam Selesai (HH:MM)") }, singleLine = true, modifier = Modifier.weight(1f))
            }

            OutlinedTextField(value = ruangan, onValueChange = { ruangan = it }, label = { Text("Ruangan / Lab") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = targetPertemuan,
                    onValueChange = { targetPertemuan = it },
                    label = { Text("Target Pertemuan") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = tarif,
                    onValueChange = { tarif = it },
                    label = { Text("Tarif / Sesi (IDR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            DynamicFieldsEditor(fields = dynamicFields, onFieldsChange = { dynamicFields = it })

            Button(
                onClick = {
                    viewModel.saveJadwal(
                        jadwalId = if (isEdit) jadwalId else null,
                        idAsisten = selectedAsistenId,
                        matakuliah = matakuliah,
                        kelas = kelas,
                        hari = hari,
                        jamMulai = jamMulai,
                        jamSelesai = jamSelesai,
                        ruangan = ruangan,
                        targetPertemuanText = targetPertemuan,
                        tarifText = tarif,
                        dynamicFields = dynamicFields.toDynamicFieldsMap(),
                        onSaved = onNavigateBack
                    )
                },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(if (isEdit) "Simpan Perubahan" else "Simpan Jadwal")
            }
        }
    }
}
