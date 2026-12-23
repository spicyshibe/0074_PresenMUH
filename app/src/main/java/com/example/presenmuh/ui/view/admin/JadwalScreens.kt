package com.example.presenmuh.ui.view.admin

import android.app.TimePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presenmuh.data.local.ContentUriHelper
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.ui.components.*
import com.example.presenmuh.ui.theme.*
import com.example.presenmuh.ui.viewmodel.JadwalViewModel

@Composable
fun ManageJadwalScreen(
    viewModel: JadwalViewModel,
    onSelectBottomTab: (AdminNavTab) -> Unit,
    onNavigateForm: (Int) -> Unit,
    onNavigateDetail: (Int) -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    var deleteId by remember { mutableStateOf<Int?>(null) }
    var showCsvDialog by remember { mutableStateOf(false) }
    var pickedCsv by remember { mutableStateOf<PickedFilePayload?>(null) }
    var csvLocalError by remember { mutableStateOf<String?>(null) }

    val csvPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            ContentUriHelper.readUriBytes(context, uri, "jadwal.csv", "text/csv")
                .onSuccess {
                    pickedCsv = it
                    csvLocalError = null
                }
                .onFailure { csvLocalError = it.message }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadJadwal()
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AdminBottomNav(selectedTab = AdminNavTab.JADWAL, onSelect = onSelectBottomTab) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                FigmaScreenHeader(title = "Jadwal")
                CompactSearchField(
                    query = state.searchQuery,
                    onQueryChange = { viewModel.updateSearch(it) },
                    placeholder = "Cari hari, matakuliah, kelas, ruangan..."
                )
                Spacer(Modifier.height(12.dp))
                ErrorBanner(csvLocalError ?: state.errorMessage)
                if (!state.successMessage.isNullOrBlank()) {
                    Surface(color = BadgeActiveBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(state.successMessage!!, color = BadgeActiveText, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                }

                if (state.isLoading && state.jadwalList.isEmpty()) {
                    LoadingBox()
                } else {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, LavenderBorder),
                        color = WhiteBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            Row(
                                modifier = Modifier
                                    .width(560.dp)
                                    .background(LavenderSurface)
                                    .padding(vertical = 10.dp, horizontal = 10.dp)
                            ) {
                                Text("Hari", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.width(64.dp))
                                Text("Jam", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.width(92.dp))
                                Text("Mata Kuliah", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.width(126.dp))
                                Text("Kls", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.width(48.dp))
                                Text("Ruangan", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.width(82.dp))
                                Text("Action", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.width(134.dp))
                            }
                            HorizontalDivider(color = SubtleDivider, modifier = Modifier.width(560.dp))
                            if (state.jadwalList.isEmpty()) {
                                Box(modifier = Modifier.width(340.dp)) {
                                    EmptyStateView("Belum ada jadwal mengajar.")
                                }
                            } else {
                                state.jadwalList.forEachIndexed { idx, j ->
                                    Row(
                                        modifier = Modifier
                                            .width(560.dp)
                                            .padding(vertical = 8.dp, horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(j.hari, fontSize = 11.sp, color = PurpleInk, modifier = Modifier.width(64.dp))
                                        Text("${j.jamMasuk.take(5)}-${j.jamKeluar.take(5)}", fontSize = 11.sp, color = MutedText, modifier = Modifier.width(92.dp))
                                        Text(j.matakuliah, fontSize = 11.sp, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(126.dp))
                                        Text(j.kelas ?: "-", fontSize = 11.sp, color = MutedText, modifier = Modifier.width(48.dp))
                                        Text(j.ruangan, fontSize = 11.sp, color = MutedText, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(82.dp))
                                        Box(modifier = Modifier.width(134.dp)) {
                                            FigmaTableActionGroup(
                                                onEdit = { onNavigateForm(j.id) },
                                                onDelete = { deleteId = j.id },
                                                onDetails = { onNavigateDetail(j.id) }
                                            )
                                        }
                                    }
                                    if (idx < state.jadwalList.lastIndex) {
                                        HorizontalDivider(color = SubtleDivider, modifier = Modifier.width(560.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(92.dp))
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FigmaPrimaryPillButton(
                    text = "Upload CSV",
                    onClick = {
                        pickedCsv = null
                        showCsvDialog = true
                    }
                )
                FloatingActionButton(
                    onClick = { onNavigateForm(0) },
                    containerColor = PurplePrimary,
                    contentColor = WhiteBg,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah Jadwal")
                }
            }
        }
    }

    deleteId?.let { id ->
        FigmaConfirmDialog(
            title = "Konfirmasi Hapus",
            message = "Anda yakin untuk Menghapus Jadwal ini?",
            confirmText = "Hapus",
            onConfirm = {
                deleteId = null
                viewModel.deleteJadwal(id)
            },
            onDismiss = { deleteId = null }
        )
    }

    if (showCsvDialog) {
        FigmaCsvUploadDialog(
            fieldLabel = "Data Jadwal :",
            selectedFileName = pickedCsv?.fileName,
            isLoading = state.isLoading,
            onPickFile = { csvPicker.launch(arrayOf("text/*", "text/csv", "application/vnd.ms-excel")) },
            onUpload = {
                pickedCsv?.let {
                    showCsvDialog = false
                    viewModel.importCsv(it)
                }
            },
            onDismiss = { showCsvDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JadwalFormScreen(
    jadwalId: Int,
    viewModel: JadwalViewModel,
    onSelectBottomTab: (AdminNavTab) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()

    var hari by remember { mutableStateOf("Senin") }
    var selectedMkId by remember { mutableStateOf<Int?>(null) }
    var jamMasuk by remember { mutableStateOf("") }
    var jamKeluar by remember { mutableStateOf("") }
    var ruangan by remember { mutableStateOf("") }
    var kelas by remember { mutableStateOf("") }
    var selectedInstrukturId by remember { mutableStateOf<Int?>(null) }
    var selectedAsistenIds by remember { mutableStateOf<List<Int>>(emptyList()) }
    var dynamicFields by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }

    var showHariMenu by remember { mutableStateOf(false) }
    var showMkMenu by remember { mutableStateOf(false) }
    var showInstrukturMenu by remember { mutableStateOf(false) }
    var showAsistenDialog by remember { mutableStateOf(false) }
    var showConfirmSave by remember { mutableStateOf(false) }
    var initialized by remember(jadwalId) { mutableStateOf(false) }

    LaunchedEffect(jadwalId) {
        viewModel.clearMessages()
        viewModel.loadFormDependencies(jadwalId)
    }

    LaunchedEffect(state.selectedJadwal) {
        if (!initialized && jadwalId > 0 && state.selectedJadwal != null) {
            val j = state.selectedJadwal!!
            hari = j.hari
            selectedMkId = j.idMatakuliah
            jamMasuk = j.jamMasuk.take(5)
            jamKeluar = j.jamKeluar.take(5)
            ruangan = j.ruangan
            kelas = j.kelas ?: ""
            selectedInstrukturId = j.idInstruktur
            selectedAsistenIds = j.asistenIds
            dynamicFields = j.dynamicFields?.entries?.map { it.key to it.value } ?: emptyList()
            initialized = true
        }
    }

    val openTimePicker: (Boolean) -> Unit = { isMasuk ->
        val cur = (if (isMasuk) jamMasuk else jamKeluar).split(":")
        val h = cur.getOrNull(0)?.toIntOrNull() ?: 8
        val m = cur.getOrNull(1)?.toIntOrNull() ?: 0
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                val fmt = String.format("%02d:%02d", hourOfDay, minute)
                if (isMasuk) jamMasuk = fmt else jamKeluar = fmt
            },
            h,
            m,
            true
        ).show()
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AdminBottomNav(selectedTab = AdminNavTab.JADWAL, onSelect = onSelectBottomTab) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FigmaScreenHeader(
                title = "Jadwal",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )

            ErrorBanner(state.errorMessage)

            // Hari
            Column {
                Text("Hari", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PurpleInk, modifier = Modifier.padding(bottom = 6.dp))
                ExposedDropdownMenuBox(expanded = showHariMenu, onExpandedChange = { showHariMenu = !showHariMenu }) {
                    OutlinedTextField(
                        value = hari,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showHariMenu) },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurplePrimary, unfocusedBorderColor = LavenderBorder),
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = showHariMenu, onDismissRequest = { showHariMenu = false }, containerColor = WhiteBg) {
                        listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu").forEach { d ->
                            DropdownMenuItem(text = { Text(d) }, onClick = { hari = d; showHariMenu = false })
                        }
                    }
                }
            }

            // Mata Kuliah
            val mkLabel = state.matakuliahOptions.find { it.id == selectedMkId }?.let { "${it.namaMatakuliah} (SMT ${it.semester})" } ?: ""
            Column {
                Text("Mata Kuliah", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PurpleInk, modifier = Modifier.padding(bottom = 6.dp))
                ExposedDropdownMenuBox(expanded = showMkMenu, onExpandedChange = { showMkMenu = !showMkMenu }) {
                    OutlinedTextField(
                        value = mkLabel,
                        onValueChange = {},
                        readOnly = true,
                        placeholder = { Text("Pilih mata kuliah", fontSize = 13.sp, color = MutedText) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showMkMenu) },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurplePrimary, unfocusedBorderColor = LavenderBorder),
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = showMkMenu, onDismissRequest = { showMkMenu = false }, containerColor = WhiteBg) {
                        state.matakuliahOptions.forEach { mk ->
                            DropdownMenuItem(
                                text = { Text("${mk.namaMatakuliah} (SMT ${mk.semester} / ${mk.tahunAjaran})") },
                                onClick = { selectedMkId = mk.id; showMkMenu = false }
                            )
                        }
                    }
                }
            }

            // Side-by-side Jam masuk & Jam keluar matching Figma 21_admin_form_jadwal
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FigmaLabeledField(
                    label = "Jam masuk",
                    value = jamMasuk,
                    onValueChange = {},
                    placeholder = "HH:mm",
                    readOnly = true,
                    trailingIcon = { Icon(Icons.Filled.Schedule, contentDescription = null, tint = MutedText, modifier = Modifier.size(18.dp)) },
                    onClickReadOnly = { openTimePicker(true) },
                    modifier = Modifier.weight(1f)
                )
                FigmaLabeledField(
                    label = "Jam keluar",
                    value = jamKeluar,
                    onValueChange = {},
                    placeholder = "HH:mm",
                    readOnly = true,
                    trailingIcon = { Icon(Icons.Filled.Schedule, contentDescription = null, tint = MutedText, modifier = Modifier.size(18.dp)) },
                    onClickReadOnly = { openTimePicker(false) },
                    modifier = Modifier.weight(1f)
                )
            }

            FigmaLabeledField(
                label = "Ruangan",
                value = ruangan,
                onValueChange = { ruangan = it },
                placeholder = "Contoh: Lab Komputer 1"
            )

            // Resolved OI-02: optional Kls field matching table column
            FigmaLabeledField(
                label = "Kelas (Opsional)",
                value = kelas,
                onValueChange = { kelas = it },
                placeholder = "Contoh: TI-A"
            )

            // Nama Instruktur
            val instLabel = state.instrukturOptions.find { it.id == selectedInstrukturId }?.nama ?: ""
            Column {
                Text("Nama Instruktur", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PurpleInk, modifier = Modifier.padding(bottom = 6.dp))
                ExposedDropdownMenuBox(expanded = showInstrukturMenu, onExpandedChange = { showInstrukturMenu = !showInstrukturMenu }) {
                    OutlinedTextField(
                        value = instLabel,
                        onValueChange = {},
                        readOnly = true,
                        placeholder = { Text("Pilih instruktur", fontSize = 13.sp, color = MutedText) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showInstrukturMenu) },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurplePrimary, unfocusedBorderColor = LavenderBorder),
                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = showInstrukturMenu, onDismissRequest = { showInstrukturMenu = false }, containerColor = WhiteBg) {
                        state.instrukturOptions.forEach { u ->
                            DropdownMenuItem(
                                text = { Text(u.nama) },
                                onClick = { selectedInstrukturId = u.id; showInstrukturMenu = false }
                            )
                        }
                    }
                }
            }

            // Nama Asisten (multi-select)
            val asistenLabel = state.asistenOptions
                .filter { it.id in selectedAsistenIds }
                .joinToString(", ") { it.nama }
            FigmaLabeledField(
                label = "Nama Asisten",
                value = asistenLabel,
                onValueChange = {},
                placeholder = "Pilih asisten",
                readOnly = true,
                trailingIcon = { Icon(Icons.Filled.ExpandMore, contentDescription = null, tint = MutedText) },
                onClickReadOnly = { showAsistenDialog = true }
            )

            CollapsibleDynamicFieldsSection(
                fields = dynamicFields,
                onFieldsChange = { dynamicFields = it }
            )

            Spacer(Modifier.height(6.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                FigmaPrimaryPillButton(
                    text = "Simpan",
                    isLoading = state.isLoading,
                    onClick = { showConfirmSave = true }
                )
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    if (showConfirmSave) {
        FigmaConfirmDialog(
            title = "Konfirmasi",
            message = "Anda yakin untuk menyimpan data Jadwal ini?",
            confirmText = "Simpan",
            onConfirm = {
                showConfirmSave = false
                viewModel.saveJadwal(
                    jadwalId = jadwalId,
                    idMatakuliah = selectedMkId,
                    hari = hari,
                    jamMasuk = jamMasuk,
                    jamKeluar = jamKeluar,
                    ruangan = ruangan,
                    kelas = kelas,
                    idInstruktur = selectedInstrukturId,
                    asistenIds = selectedAsistenIds,
                    dynamicFields = dynamicFields.toDynamicFieldsMap(),
                    onSaved = onNavigateBack
                )
            },
            onDismiss = { showConfirmSave = false }
        )
    }

    if (showAsistenDialog) {
        AlertDialog(
            onDismissRequest = { showAsistenDialog = false },
            containerColor = WhiteBg,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Pilih Nama Asisten", fontWeight = FontWeight.Bold, color = PurpleInk) },
            text = {
                Column(modifier = Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState())) {
                    if (state.asistenOptions.isEmpty()) {
                        Text("Belum ada pengguna berstatus ASISTEN.", color = MutedText, fontSize = 13.sp)
                    } else {
                        state.asistenOptions.forEach { u ->
                            val checked = u.id in selectedAsistenIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedAsistenIds = if (checked) selectedAsistenIds - u.id else selectedAsistenIds + u.id
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { c ->
                                        selectedAsistenIds = if (c) selectedAsistenIds + u.id else selectedAsistenIds - u.id
                                    }
                                )
                                Text("${u.nama} (${u.username})", fontSize = 13.sp, color = PurpleInk)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAsistenDialog = false },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                ) { Text("Selesai") }
            }
        )
    }
}

@Composable
fun JadwalDetailScreen(
    jadwalId: Int,
    viewModel: JadwalViewModel,
    onSelectBottomTab: (AdminNavTab) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateEdit: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(jadwalId) {
        viewModel.loadDetail(jadwalId)
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AdminBottomNav(selectedTab = AdminNavTab.JADWAL, onSelect = onSelectBottomTab) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 18.dp)
                .verticalScroll(rememberScrollState())
        ) {
            FigmaScreenHeader(
                title = "Detail Jadwal",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
            ErrorBanner(state.errorMessage)
            if (state.isLoading) {
                LoadingBox()
            } else {
                state.selectedJadwal?.let { j ->
                    val rows = buildList {
                        add("Hari" to j.hari)
                        add("Nama" to j.matakuliah)
                        add("Jam Masuk" to "${j.jamMasuk.take(5)} WIB")
                        add("Jam Keluar" to "${j.jamKeluar.take(5)} WIB")
                        add("Ruangan" to j.ruangan)
                        if (!j.kelas.isNullOrBlank()) add("Kelas" to j.kelas)
                        add("Nama Instruktur" to (j.namaInstruktur ?: "—"))
                        add("Nama Asisten" to j.namaAsisten.ifBlank { "—" })
                        j.dynamicFields?.forEach { (k, v) -> add(k to v) }
                    }
                    FigmaDetailCard(rows = rows)
                    Spacer(Modifier.height(24.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        FigmaPrimaryPillButton(text = "Ubah", onClick = { onNavigateEdit(j.id) })
                    }
                }
            }
        }
    }
}
