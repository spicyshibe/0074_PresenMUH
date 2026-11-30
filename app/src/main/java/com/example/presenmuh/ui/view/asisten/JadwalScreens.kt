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
import androidx.compose.material.icons.filled.Schedule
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
import com.example.presenmuh.data.model.JadwalPertemuanDto
import com.example.presenmuh.ui.components.*
import com.example.presenmuh.ui.theme.BadgeInfoBg
import com.example.presenmuh.ui.theme.BadgeInfoText
import com.example.presenmuh.ui.viewmodel.JadwalViewModel

@Composable
fun JadwalListScreen(
    isAdmin: Boolean,
    viewModel: JadwalViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToForm: (Int) -> Unit,
    onNavigateToPertemuan: (Int) -> Unit,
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
            if (isAdmin) {
                FloatingActionButton(onClick = { onNavigateToForm(0) }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah Mata Kuliah")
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
            if (!isAdmin) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = BadgeInfoBg),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Mata kuliah dan tarif ditentukan oleh Admin. Anda dapat mengatur jadwal & materi tiap pertemuan (1-16) serta mengisi presensi kelas Anda.",
                        color = BadgeInfoText,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            SearchBarField(
                query = state.searchQuery,
                onQueryChange = { viewModel.loadSchedules(query = it) },
                placeholder = "Cari matakuliah, hari, kelas, atau ruang..."
            )
            ErrorBanner(state.errorMessage)

            if (state.isLoading) {
                LoadingBox()
            } else if (state.schedules.isEmpty()) {
                EmptyStateView(
                    if (isAdmin) "Belum ada mata kuliah & jadwal asistensi."
                    else "Belum ada mata kuliah yang ditugaskan Admin untuk Anda."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.schedules, key = { it.id }) { jadwal ->
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${jadwal.matakuliah} (${jadwal.kelas})",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            "${jadwal.hari}, ${jadwal.jamMulai.take(5)} - ${jadwal.jamSelesai.take(5)} WIB • ${jadwal.ruangan}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            "Asisten: ${jadwal.namaAsisten ?: "-"} • Pertemuan: ${jadwal.pertemuanCount} • Hadir: ${jadwal.hadirCount}/${jadwal.targetPertemuan}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        if (isAdmin) {
                                            Text(
                                                "Tarif/Sesi: Rp ${jadwal.tarifPerPertemuan}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    if (isAdmin) {
                                        Row {
                                            IconButton(onClick = { onNavigateToForm(jadwal.id) }) {
                                                Icon(Icons.Filled.Edit, contentDescription = "Edit Mata Kuliah")
                                            }
                                            IconButton(onClick = { deleteTarget = jadwal }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Hapus Mata Kuliah", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { onNavigateToPertemuan(jadwal.id) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Atur Pertemuan")
                                    }
                                    Button(
                                        onClick = { onNavigateToPresensi(jadwal.id) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Presensi Kehadiran Asisten")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (isAdmin) {
        deleteTarget?.let { target ->
            ConfirmDeleteDialog(
                title = "Hapus Mata Kuliah",
                message = "Hapus ${target.matakuliah} (${target.kelas})? Seluruh jadwal pertemuan, materi, dan presensi terkait ikut terhapus.",
                onConfirm = {
                    viewModel.deleteJadwal(target.id)
                    deleteTarget = null
                },
                onDismiss = { deleteTarget = null }
            )
        }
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
    var targetPertemuan by remember { mutableStateOf("16") }
    var tarif by remember { mutableStateOf("50000") }
    var selectedAsistenId by remember { mutableStateOf<Int?>(null) }
    var dynamicFields by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var hariMenu by remember { mutableStateOf(false) }
    var asistenMenu by remember { mutableStateOf(false) }

    val days = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")

    LaunchedEffect(jadwalId, isAdmin) {
        if (isAdmin) {
            viewModel.clearError()
            viewModel.loadFormDependencies(jadwalId, true)
        }
    }

    LaunchedEffect(state.selectedSchedule, state.assistants) {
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
        } else if (!isEdit && selectedAsistenId == null && state.assistants.isNotEmpty()) {
            selectedAsistenId = state.assistants.first().id
        }
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = if (isEdit) "Edit Mata Kuliah & Asistensi" else "Assign Mata Kuliah Asisten",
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
            if (!isAdmin) {
                ErrorBanner("Hanya Admin yang berwenang menambah, mengubah mata kuliah, atau menetapkan tarif gaji.")
                OutlinedButton(onClick = onNavigateBack, modifier = Modifier.fillMaxWidth()) {
                    Text("Kembali")
                }
                return@Column
            }

            ErrorBanner(state.errorMessage)

            ExposedDropdownMenuBox(expanded = asistenMenu, onExpandedChange = { asistenMenu = !asistenMenu }) {
                val chosen = state.assistants.find { it.id == selectedAsistenId }
                OutlinedTextField(
                    value = chosen?.let { "${it.nama} (${it.nomorInduk})" } ?: "Pilih Asisten Pengampu",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Assign ke Asisten") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = asistenMenu) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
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

            OutlinedTextField(value = matakuliah, onValueChange = { matakuliah = it }, label = { Text("Nama Mata Kuliah") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = kelas, onValueChange = { kelas = it }, label = { Text("Kelas (contoh: TI-A)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            ExposedDropdownMenuBox(expanded = hariMenu, onExpandedChange = { hariMenu = !hariMenu }) {
                OutlinedTextField(
                    value = hari,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Hari Default") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = hariMenu) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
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

            OutlinedTextField(value = ruangan, onValueChange = { ruangan = it }, label = { Text("Ruangan / Lab Default") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = targetPertemuan,
                    onValueChange = { targetPertemuan = it },
                    label = { Text("Target Pertemuan (1-16)") },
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
                Text(if (isEdit) "Simpan Perubahan Mata Kuliah" else "Simpan & Assign Asisten")
            }
        }
    }
}

@Composable
fun PertemuanListScreen(
    jadwalId: Int,
    viewModel: JadwalViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToForm: (Int, Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var deleteTarget by remember { mutableStateOf<JadwalPertemuanDto?>(null) }

    LaunchedEffect(jadwalId) {
        viewModel.loadPertemuan(jadwalId)
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = stringResource(R.string.title_pertemuan_list),
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        floatingActionButton = {
            if (state.pertemuanList.size < 16) {
                FloatingActionButton(onClick = { onNavigateToForm(jadwalId, 0) }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah Pertemuan & Materi")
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
            state.selectedSchedule?.let { j ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("${j.matakuliah} (${j.kelas})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Asisten: ${j.namaAsisten ?: "-"} • Jadwal Baku: ${j.hari}, ${j.jamMulai.take(5)}-${j.jamSelesai.take(5)} (${j.ruangan})",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            SearchBarField(
                query = state.pertemuanSearchQuery,
                onQueryChange = { viewModel.loadPertemuan(jadwalId, query = it) },
                placeholder = "Cari pertemuan, judul materi, hari, ruang, atau tanggal..."
            )
            ErrorBanner(state.errorMessage)

            if (state.isLoading) {
                LoadingBox()
            } else if (state.pertemuanList.isEmpty()) {
                EmptyStateView("Belum ada pertemuan & materi untuk mata kuliah ini.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.pertemuanList, key = { it.id }) { p ->
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Schedule,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            "P${p.pertemuanKe}: ${p.judulMateri.ifBlank { "Belum ada judul materi" }}",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                    }
                                    if (!p.deskripsiMateri.isNullOrBlank()) {
                                        Text(
                                            p.deskripsiMateri,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        "${p.hari} (${p.tanggalPertemuan.take(10)}) • ${p.jamMulai.take(5)} - ${p.jamSelesai.take(5)} WIB • ${p.ruangan}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                    if (!p.catatanPerubahan.isNullOrBlank()) {
                                        Text(
                                            "Catatan: ${p.catatanPerubahan}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (!p.dynamicFields.isNullOrEmpty()) {
                                        Text(
                                            p.dynamicFields.entries.joinToString(" • ") { "${it.key}: ${it.value}" },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    p.statusPresensi?.let { status ->
                                        StatusBadge(status)
                                    }
                                }
                                Row {
                                    IconButton(onClick = { onNavigateToForm(jadwalId, p.id) }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Ubah Pertemuan & Materi")
                                    }
                                    IconButton(onClick = { deleteTarget = p }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Hapus Pertemuan", tint = MaterialTheme.colorScheme.error)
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
            title = "Hapus Sesi Pertemuan",
            message = "Hapus Pertemuan ${target.pertemuanKe} (${target.judulMateri})? Catatan presensi pada pertemuan ini ikut terhapus.",
            onConfirm = {
                viewModel.deletePertemuan(jadwalId, target.id)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PertemuanFormScreen(
    jadwalId: Int,
    pertemuanId: Int,
    viewModel: JadwalViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val isEdit = pertemuanId > 0

    var pertemuanKe by remember { mutableStateOf("1") }
    var judulMateri by remember { mutableStateOf("") }
    var deskripsiMateri by remember { mutableStateOf("") }
    var hari by remember { mutableStateOf("Senin") }
    var tanggalPertemuan by remember { mutableStateOf("") }
    var jamMulai by remember { mutableStateOf("08:00") }
    var jamSelesai by remember { mutableStateOf("10:00") }
    var ruangan by remember { mutableStateOf("") }
    var catatanPerubahan by remember { mutableStateOf("") }
    var dynamicFields by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var hariMenu by remember { mutableStateOf(false) }

    val days = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")

    LaunchedEffect(jadwalId, pertemuanId) {
        viewModel.clearError()
        viewModel.loadPertemuanDetail(jadwalId, pertemuanId)
    }

    LaunchedEffect(pertemuanId, state.selectedPertemuan, state.selectedSchedule, state.nextPertemuanKe) {
        val p = state.selectedPertemuan
        if (isEdit && p != null && p.id == pertemuanId) {
            pertemuanKe = p.pertemuanKe.toString()
            judulMateri = p.judulMateri
            deskripsiMateri = p.deskripsiMateri ?: ""
            hari = p.hari
            tanggalPertemuan = p.tanggalPertemuan.take(10)
            jamMulai = p.jamMulai.take(5)
            jamSelesai = p.jamSelesai.take(5)
            ruangan = p.ruangan
            catatanPerubahan = p.catatanPerubahan ?: ""
            dynamicFields = p.dynamicFields?.entries?.map { it.key to it.value } ?: emptyList()
        } else if (!isEdit) {
            val j = state.selectedSchedule
            pertemuanKe = state.nextPertemuanKe.toString()
            judulMateri = ""
            deskripsiMateri = ""
            hari = j?.hari ?: "Senin"
            tanggalPertemuan = ""
            jamMulai = j?.jamMulai?.take(5) ?: "08:00"
            jamSelesai = j?.jamSelesai?.take(5) ?: "10:00"
            ruangan = j?.ruangan ?: ""
            catatanPerubahan = ""
            dynamicFields = emptyList()
        }
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = stringResource(R.string.title_pertemuan_form),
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

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    val matkul = state.selectedPertemuan?.matakuliah ?: state.selectedSchedule?.matakuliah ?: "Mata Kuliah"
                    val kelas = state.selectedPertemuan?.kelas ?: state.selectedSchedule?.kelas ?: "-"
                    Text(
                        "$matkul ($kelas)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        if (isEdit) {
                            "Pertemuan ke-$pertemuanKe • Tanggal presensi otomatis menyesuaikan tanggal di bawah."
                        } else {
                            "Tambah Pertemuan (1-16) & Materi baru • Entri presensi otomatis terbentuk."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (!isEdit) {
                OutlinedTextField(
                    value = pertemuanKe,
                    onValueChange = { pertemuanKe = it },
                    label = { Text("Pertemuan Ke- (1-16)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = judulMateri,
                onValueChange = { judulMateri = it },
                label = { Text("Judul Materi Pertemuan") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = deskripsiMateri,
                onValueChange = { deskripsiMateri = it },
                label = { Text("Deskripsi Materi (opsional)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(expanded = hariMenu, onExpandedChange = { hariMenu = !hariMenu }) {
                OutlinedTextField(
                    value = hari,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Hari Pertemuan") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = hariMenu) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(expanded = hariMenu, onDismissRequest = { hariMenu = false }) {
                    days.forEach { d ->
                        DropdownMenuItem(text = { Text(d) }, onClick = { hari = d; hariMenu = false })
                    }
                }
            }

            OutlinedTextField(
                value = tanggalPertemuan,
                onValueChange = { tanggalPertemuan = it },
                label = {
                    Text(
                        if (isEdit) "Tanggal Pertemuan (YYYY-MM-DD)"
                        else "Tanggal Pertemuan (YYYY-MM-DD, kosongkan untuk otomatis)"
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = jamMulai,
                    onValueChange = { jamMulai = it },
                    label = { Text("Jam Mulai (HH:MM)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = jamSelesai,
                    onValueChange = { jamSelesai = it },
                    label = { Text("Jam Selesai (HH:MM)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = ruangan,
                onValueChange = { ruangan = it },
                label = { Text("Ruangan / Lab") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = catatanPerubahan,
                onValueChange = { catatanPerubahan = it },
                label = { Text("Catatan Perubahan Jadwal (opsional)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            DynamicFieldsEditor(fields = dynamicFields, onFieldsChange = { dynamicFields = it })

            Button(
                onClick = {
                    viewModel.savePertemuan(
                        jadwalId = jadwalId,
                        pertemuanId = if (isEdit) pertemuanId else null,
                        pertemuanKeText = pertemuanKe,
                        hari = hari,
                        tanggalPertemuan = tanggalPertemuan,
                        jamMulai = jamMulai,
                        jamSelesai = jamSelesai,
                        ruangan = ruangan,
                        judulMateri = judulMateri,
                        deskripsiMateri = deskripsiMateri,
                        catatanPerubahan = catatanPerubahan,
                        dynamicFields = dynamicFields.toDynamicFieldsMap(),
                        onSaved = onNavigateBack
                    )
                },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(if (isEdit) "Simpan Pertemuan & Materi" else "Tambah Pertemuan & Materi")
            }
        }
    }
}
