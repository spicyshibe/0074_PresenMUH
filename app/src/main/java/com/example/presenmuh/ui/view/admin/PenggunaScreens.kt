package com.example.presenmuh.ui.view.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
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
import com.example.presenmuh.ui.viewmodel.AsistenViewModel

@Composable
fun ManagePenggunaScreen(
    viewModel: AsistenViewModel,
    onSelectBottomTab: (AdminNavTab) -> Unit,
    onNavigateForm: (Int) -> Unit,
    onNavigateDetail: (Int) -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    var deleteUserId by remember { mutableStateOf<Int?>(null) }
    var showCsvDialog by remember { mutableStateOf(false) }
    var pickedCsv by remember { mutableStateOf<PickedFilePayload?>(null) }
    var csvLocalError by remember { mutableStateOf<String?>(null) }

    val csvPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            ContentUriHelper.readUriBytes(context, uri, "pengguna.csv", "text/csv")
                .onSuccess {
                    pickedCsv = it
                    csvLocalError = null
                }
                .onFailure { csvLocalError = it.message }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadUsers()
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AdminBottomNav(selectedTab = AdminNavTab.PENGGUNA, onSelect = onSelectBottomTab) }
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
                FigmaScreenHeader(title = "Manage Pengguna")
                CompactSearchField(
                    query = state.searchQuery,
                    onQueryChange = { viewModel.updateSearch(it) },
                    placeholder = "Cari nama, status, username..."
                )
                Spacer(Modifier.height(12.dp))
                ErrorBanner(csvLocalError ?: state.errorMessage)
                if (!state.successMessage.isNullOrBlank()) {
                    Surface(color = BadgeActiveBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(state.successMessage!!, color = BadgeActiveText, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                }

                if (state.isLoading && state.users.isEmpty()) {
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
                                Text("Nama", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 12.sp, modifier = Modifier.weight(0.34f))
                                Text("Status", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 12.sp, modifier = Modifier.weight(0.24f))
                                Text("Action", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 12.sp, modifier = Modifier.weight(0.42f))
                            }
                            HorizontalDivider(color = SubtleDivider)
                            if (state.users.isEmpty()) {
                                EmptyStateView("Belum ada data pengguna.")
                            } else {
                                state.users.forEachIndexed { idx, user ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp, horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(user.nama, fontSize = 12.sp, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.34f))
                                        Text(user.status ?: "ASISTEN", fontSize = 11.sp, color = PurpleHeaderInk, fontWeight = FontWeight.Medium, modifier = Modifier.weight(0.24f))
                                        Box(modifier = Modifier.weight(0.42f)) {
                                            FigmaTableActionGroup(
                                                onEdit = { onNavigateForm(user.id) },
                                                onDelete = { deleteUserId = user.id },
                                                onDetails = { onNavigateDetail(user.id) }
                                            )
                                        }
                                    }
                                    if (idx < state.users.lastIndex) {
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
                    Icon(Icons.Filled.Add, contentDescription = "Tambah Pengguna")
                }
            }
        }
    }

    deleteUserId?.let { uid ->
        FigmaConfirmDialog(
            title = "Konfirmasi Hapus",
            message = "Anda yakin untuk Menghapus Pengguna ini?",
            confirmText = "Hapus",
            isDestructive = false,
            onConfirm = {
                deleteUserId = null
                viewModel.deleteUser(uid)
            },
            onDismiss = { deleteUserId = null }
        )
    }

    if (showCsvDialog) {
        FigmaCsvUploadDialog(
            fieldLabel = "Data Pengguna :",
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

    if (state.oneTimeCredentials.isNotEmpty()) {
        FigmaOneTimeCredentialsDialog(
            credentials = state.oneTimeCredentials,
            onDismiss = { viewModel.dismissCredentials() }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PenggunaFormScreen(
    userId: Int,
    viewModel: AsistenViewModel,
    onSelectBottomTab: (AdminNavTab) -> Unit,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    var nama by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("ASISTEN") }
    var selectedJadwalIds by remember { mutableStateOf<List<Int>>(emptyList()) }
    var customUsername by remember { mutableStateOf("") }
    var customPassword by remember { mutableStateOf("") }
    var dynamicFields by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var showStatusMenu by remember { mutableStateOf(false) }
    var showJadwalPickerDialog by remember { mutableStateOf(false) }
    var showCredOptions by remember { mutableStateOf(false) }
    var showConfirmSave by remember { mutableStateOf(false) }
    var initialized by remember(userId) { mutableStateOf(false) }

    LaunchedEffect(userId) {
        viewModel.clearMessages()
        viewModel.loadFormDependencies(userId)
    }

    LaunchedEffect(state.selectedUser) {
        if (!initialized && userId > 0 && state.selectedUser != null) {
            val u = state.selectedUser!!
            nama = u.nama
            status = u.status ?: "ASISTEN"
            selectedJadwalIds = u.jadwalIds
            customUsername = u.username
            dynamicFields = u.dynamicFields?.entries?.map { it.key to it.value } ?: emptyList()
            initialized = true
        }
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AdminBottomNav(selectedTab = AdminNavTab.PENGGUNA, onSelect = onSelectBottomTab) }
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
                title = "Pengguna",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )

            ErrorBanner(state.errorMessage)

            FigmaLabeledField(
                label = "Nama",
                value = nama,
                onValueChange = { nama = it },
                placeholder = "Masukkan nama"
            )

            Column {
                Text("Status", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PurpleInk, modifier = Modifier.padding(bottom = 6.dp))
                ExposedDropdownMenuBox(
                    expanded = showStatusMenu,
                    onExpandedChange = { showStatusMenu = !showStatusMenu }
                ) {
                    OutlinedTextField(
                        value = status,
                        onValueChange = {},
                        readOnly = true,
                        placeholder = { Text("Pilih status", fontSize = 13.sp, color = MutedText) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showStatusMenu) },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PurplePrimary,
                            unfocusedBorderColor = LavenderBorder
                        ),
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = showStatusMenu,
                        onDismissRequest = { showStatusMenu = false },
                        containerColor = WhiteBg
                    ) {
                        listOf("INSTRUKTUR", "ASISTEN").forEach { st ->
                            DropdownMenuItem(
                                text = { Text(st) },
                                onClick = {
                                    status = st
                                    showStatusMenu = false
                                }
                            )
                        }
                    }
                }
            }

            val jadwalSummary = state.scheduleOptions
                .filter { it.id in selectedJadwalIds }
                .joinToString(", ") { "${it.matakuliah} (${it.hari})" }
            FigmaLabeledField(
                label = "Jadwal",
                value = jadwalSummary,
                onValueChange = {},
                placeholder = "Pilih jadwal",
                readOnly = true,
                trailingIcon = { Icon(Icons.Filled.ExpandMore, contentDescription = null, tint = MutedText) },
                onClickReadOnly = { showJadwalPickerDialog = true }
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = LavenderLight,
                border = BorderStroke(1.dp, LavenderBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { showCredOptions = !showCredOptions },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (userId == 0) "Kredensial Default Otomatis (Klik untuk kustom)" else "Kredensial Akun (Opsional)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PurpleHeaderInk
                        )
                        Icon(if (showCredOptions) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = PurpleHeaderInk)
                    }
                    if (showCredOptions) {
                        Spacer(Modifier.height(8.dp))
                        FigmaLabeledField(
                            label = "Username (Opsional)",
                            value = customUsername,
                            onValueChange = { customUsername = it },
                            placeholder = "Kosongkan agar digenerate otomatis"
                        )
                        Spacer(Modifier.height(8.dp))
                        FigmaLabeledField(
                            label = "Password Awal (Opsional)",
                            value = customPassword,
                            onValueChange = { customPassword = it },
                            placeholder = "Kosongkan untuk password default",
                            isPassword = true
                        )
                    }
                }
            }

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
            message = "Anda yakin untuk menyimpan data Pengguna ini?",
            confirmText = "Simpan",
            onConfirm = {
                showConfirmSave = false
                viewModel.saveUser(
                    userId = userId,
                    nama = nama,
                    status = status,
                    jadwalIds = selectedJadwalIds,
                    customUsername = customUsername,
                    customPassword = customPassword,
                    dynamicFields = dynamicFields.toDynamicFieldsMap(),
                    onCreatedOrUpdated = onNavigateBack
                )
            },
            onDismiss = { showConfirmSave = false }
        )
    }

    if (showJadwalPickerDialog) {
        AlertDialog(
            onDismissRequest = { showJadwalPickerDialog = false },
            containerColor = WhiteBg,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Pilih Jadwal Pengampu", fontWeight = FontWeight.Bold, color = PurpleInk) },
            text = {
                Column(modifier = Modifier.heightIn(max = 300.dp).verticalScroll(rememberScrollState())) {
                    if (state.scheduleOptions.isEmpty()) {
                        Text("Belum ada jadwal tersedia.", color = MutedText, fontSize = 13.sp)
                    } else {
                        state.scheduleOptions.forEach { j ->
                            val checked = j.id in selectedJadwalIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedJadwalIds = if (checked) selectedJadwalIds - j.id else selectedJadwalIds + j.id
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { isChecked ->
                                        selectedJadwalIds = if (isChecked) selectedJadwalIds + j.id else selectedJadwalIds - j.id
                                    }
                                )
                                Column {
                                    Text("${j.matakuliah} ${j.kelas?.let { "($it)" } ?: ""}", fontWeight = FontWeight.Medium, fontSize = 13.sp, color = PurpleInk)
                                    Text("${j.hari} ${j.jamMasuk.take(5)}-${j.jamKeluar.take(5)} • ${j.ruangan}", fontSize = 11.sp, color = MutedText)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showJadwalPickerDialog = false },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                ) { Text("Selesai") }
            }
        )
    }

    if (state.oneTimeCredentials.isNotEmpty()) {
        FigmaOneTimeCredentialsDialog(
            credentials = state.oneTimeCredentials,
            onDismiss = {
                viewModel.dismissCredentials()
                onNavigateBack()
            }
        )
    }
}

@Composable
fun PenggunaDetailScreen(
    userId: Int,
    viewModel: AsistenViewModel,
    onSelectBottomTab: (AdminNavTab) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateEdit: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(userId) {
        viewModel.loadUserDetail(userId)
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AdminBottomNav(selectedTab = AdminNavTab.PENGGUNA, onSelect = onSelectBottomTab) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 18.dp)
                .verticalScroll(rememberScrollState())
        ) {
            FigmaScreenHeader(
                title = "Detail Pengguna",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
            ErrorBanner(state.errorMessage)
            if (state.isLoading) {
                LoadingBox()
            } else {
                state.selectedUser?.let { u ->
                    val rows = buildList {
                        add("Nama" to u.nama)
                        add("Username" to u.username)
                        add("Status" to (u.status ?: u.role))
                        add("Telegram" to (u.telegramId ?: "—"))
                        val jadwalText = if (u.jadwalList.isEmpty()) "—" else u.jadwalList.joinToString("\n") { it.label }
                        add("Jadwal" to jadwalText)
                        u.dynamicFields?.forEach { (k, v) -> add(k to v) }
                    }
                    FigmaDetailCard(rows = rows)
                    Spacer(Modifier.height(24.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        FigmaPrimaryPillButton(
                            text = "Ubah",
                            onClick = { onNavigateEdit(u.id) }
                        )
                    }
                }
            }
        }
    }
}
