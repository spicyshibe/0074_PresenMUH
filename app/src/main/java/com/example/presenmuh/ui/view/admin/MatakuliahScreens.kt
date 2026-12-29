package com.example.presenmuh.ui.view.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presenmuh.data.local.ContentUriHelper
import com.example.presenmuh.data.local.PeriodDefaults
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.ui.components.*
import com.example.presenmuh.ui.theme.*
import com.example.presenmuh.ui.viewmodel.MatakuliahViewModel

@Composable
fun ManageMatakuliahScreen(
    viewModel: MatakuliahViewModel,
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
            ContentUriHelper.readUriBytes(context, uri, "matakuliah.csv", "text/csv")
                .onSuccess {
                    pickedCsv = it
                    csvLocalError = null
                }
                .onFailure { csvLocalError = it.message }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadList()
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AdminBottomNav(selectedTab = AdminNavTab.MATAKULIAH, onSelect = onSelectBottomTab) }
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
                FigmaScreenHeader(title = "Manage Mata Kuliah")
                CompactSearchField(
                    query = state.searchQuery,
                    onQueryChange = { viewModel.updateSearch(it) },
                    placeholder = "Cari nama matakuliah, tahun ajaran..."
                )
                Spacer(Modifier.height(12.dp))
                ErrorBanner(csvLocalError ?: state.errorMessage)
                if (!state.successMessage.isNullOrBlank()) {
                    Surface(color = BadgeActiveBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(state.successMessage!!, color = BadgeActiveText, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                }

                if (state.isLoading && state.list.isEmpty()) {
                    LoadingBox()
                } else {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, LavenderBorder),
                        color = WhiteBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(LavenderSurface)
                                    .padding(vertical = 10.dp, horizontal = 10.dp)
                            ) {
                                Text("Matakuliah", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 12.sp, modifier = Modifier.weight(0.36f))
                                Text("SMT", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 12.sp, modifier = Modifier.weight(0.11f))
                                Text("SKS", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 12.sp, modifier = Modifier.weight(0.11f))
                                Text("Action", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 12.sp, modifier = Modifier.weight(0.42f))
                            }
                            HorizontalDivider(color = SubtleDivider)
                            if (state.list.isEmpty()) {
                                EmptyStateView("Belum ada data matakuliah.")
                            } else {
                                state.list.forEachIndexed { idx, mk ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp, horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(mk.namaMatakuliah, fontSize = 12.sp, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.36f))
                                        Text("${mk.semester}", fontSize = 12.sp, color = MutedText, modifier = Modifier.weight(0.11f))
                                        Text("${mk.sks}", fontSize = 12.sp, color = MutedText, modifier = Modifier.weight(0.11f))
                                        Box(modifier = Modifier.weight(0.42f)) {
                                            FigmaTableActionGroup(
                                                onEdit = { onNavigateForm(mk.id) },
                                                onDelete = { deleteId = mk.id },
                                                onDetails = { onNavigateDetail(mk.id) }
                                            )
                                        }
                                    }
                                    if (idx < state.list.lastIndex) {
                                        HorizontalDivider(color = SubtleDivider)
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
                    Icon(Icons.Filled.Add, contentDescription = "Tambah Matakuliah")
                }
            }
        }
    }

    deleteId?.let { id ->
        FigmaConfirmDialog(
            title = "Konfirmasi Hapus",
            message = "Anda yakin untuk Menghapus Matakuliah ini?",
            confirmText = "Hapus",
            onConfirm = {
                deleteId = null
                viewModel.deleteMatakuliah(id)
            },
            onDismiss = { deleteId = null }
        )
    }

    if (showCsvDialog) {
        FigmaCsvUploadDialog(
            fieldLabel = "Data Matakuliah :",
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

@Composable
fun MatakuliahFormScreen(
    mkId: Int,
    viewModel: MatakuliahViewModel,
    onSelectBottomTab: (AdminNavTab) -> Unit,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val suggestedAcademicYear = remember { PeriodDefaults.defaultAcademicYear() }
    var nama by remember { mutableStateOf("") }
    var smt by remember { mutableStateOf("") }
    var tahunAjaran by remember(mkId) { mutableStateOf(if (mkId == 0) suggestedAcademicYear else "") }
    var sks by remember { mutableStateOf("") }
    var dynamicFields by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var showConfirmSave by remember { mutableStateOf(false) }
    var initialized by remember(mkId) { mutableStateOf(false) }

    LaunchedEffect(mkId) {
        viewModel.clearMessages()
        viewModel.loadDetail(mkId)
    }

    LaunchedEffect(state.selected) {
        if (!initialized && mkId > 0 && state.selected != null) {
            val m = state.selected!!
            nama = m.namaMatakuliah
            smt = m.semester.toString()
            tahunAjaran = m.tahunAjaran
            sks = m.sks.toString()
            dynamicFields = m.dynamicFields?.entries?.map { it.key to it.value } ?: emptyList()
            initialized = true
        }
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AdminBottomNav(selectedTab = AdminNavTab.MATAKULIAH, onSelect = onSelectBottomTab) }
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
                title = "Matakuliah",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )

            ErrorBanner(state.errorMessage)

            FigmaLabeledField(
                label = "Matakuliah",
                value = nama,
                onValueChange = { nama = it },
                placeholder = "Masukkan nama matakuliah"
            )
            FigmaLabeledField(
                label = "SMT",
                value = smt,
                onValueChange = { smt = it },
                placeholder = "Masukkan semester (1-14)",
                keyboardType = KeyboardType.Number
            )
            FigmaLabeledField(
                label = "Tahun Ajaran",
                value = tahunAjaran,
                onValueChange = { tahunAjaran = it },
                placeholder = "Contoh: $suggestedAcademicYear"
            )
            FigmaLabeledField(
                label = "SKS",
                value = sks,
                onValueChange = { sks = it },
                placeholder = "Masukkan jumlah SKS (1-6)",
                keyboardType = KeyboardType.Number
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
            message = "Anda yakin untuk menyimpan data Matakuliah ini?",
            confirmText = "Simpan",
            onConfirm = {
                showConfirmSave = false
                viewModel.saveMatakuliah(
                    id = mkId,
                    nama = nama,
                    semesterStr = smt,
                    tahunAjaran = tahunAjaran,
                    sksStr = sks,
                    dynamicFields = dynamicFields.toDynamicFieldsMap(),
                    onSaved = onNavigateBack
                )
            },
            onDismiss = { showConfirmSave = false }
        )
    }
}

@Composable
fun MatakuliahDetailScreen(
    mkId: Int,
    viewModel: MatakuliahViewModel,
    onSelectBottomTab: (AdminNavTab) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateEdit: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(mkId) {
        viewModel.loadDetail(mkId)
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AdminBottomNav(selectedTab = AdminNavTab.MATAKULIAH, onSelect = onSelectBottomTab) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 18.dp)
                .verticalScroll(rememberScrollState())
        ) {
            FigmaScreenHeader(
                title = "Detail Matakuliah",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
            ErrorBanner(state.errorMessage)
            if (state.isLoading) {
                LoadingBox()
            } else {
                state.selected?.let { m ->
                    val rows = buildList {
                        add("Matakuliah" to m.namaMatakuliah)
                        add("SMT" to m.semester.toString())
                        // Resolved OI-02: show Tahun Ajaran cleanly on Detail Matakuliah
                        add("Tahun Ajaran" to m.tahunAjaran)
                        add("SKS" to m.sks.toString())
                        m.dynamicFields?.forEach { (k, v) -> add(k to v) }
                    }
                    FigmaDetailCard(rows = rows)
                    Spacer(Modifier.height(24.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        FigmaPrimaryPillButton(
                            text = "Ubah",
                            onClick = { onNavigateEdit(m.id) }
                        )
                    }
                }
            }
        }
    }
}
