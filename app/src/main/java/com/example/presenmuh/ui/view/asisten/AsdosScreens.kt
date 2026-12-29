package com.example.presenmuh.ui.view.asisten

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presenmuh.data.local.ContentUriHelper
import com.example.presenmuh.data.local.PeriodDefaults
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.data.model.JadwalDto
import com.example.presenmuh.ui.common.UiText
import com.example.presenmuh.ui.components.*
import com.example.presenmuh.ui.theme.*
import com.example.presenmuh.ui.viewmodel.DashboardViewModel
import com.example.presenmuh.ui.viewmodel.PresensiViewModel
import com.example.presenmuh.ui.viewmodel.ProfileViewModel
import java.util.Calendar

private fun isoToDmy(iso: String): String {
    val clean = iso.take(10)
    val parts = clean.split("-")
    return if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else clean
}

@Composable
fun AsdosDashboardScreen(
    dashboardViewModel: DashboardViewModel,
    onSelectBottomTab: (AsdosNavTab) -> Unit,
    onReminderNavigateProfile: () -> Unit,
    onReminderNavigateAttendance: () -> Unit
) {
    val state by dashboardViewModel.asdosState.collectAsState()

    LaunchedEffect(Unit) {
        dashboardViewModel.loadAsdosDashboard()
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AsdosBottomNav(selectedTab = AsdosNavTab.DASHBOARD, onSelect = onSelectBottomTab) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            FigmaScreenHeader(title = "Jadwal Asistensi")
            ErrorBanner(state.errorMessage)
            if (state.errorMessage != null) Spacer(Modifier.height(10.dp))

            if (state.isLoading && state.schedules.isEmpty()) {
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
                                .padding(vertical = 10.dp, horizontal = 8.dp)
                        ) {
                            Text("Hari", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.weight(0.16f))
                            Text("Jam", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.weight(0.22f))
                            Text("Mata Kuliah", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.weight(0.32f))
                            Text("Kls", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.weight(0.12f))
                            Text("Ruangan", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.weight(0.18f))
                        }
                        HorizontalDivider(color = SubtleDivider)
                        if (state.schedules.isEmpty()) {
                            EmptyStateView("Belum ada jadwal asistensi yang ditugaskan.")
                        } else {
                            state.schedules.forEachIndexed { idx, s ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp, horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(s.hari, fontSize = 11.sp, color = PurpleInk, modifier = Modifier.weight(0.16f))
                                    Text("${s.jamMasuk.take(5)}-${s.jamKeluar.take(5)}", fontSize = 10.sp, color = MutedText, modifier = Modifier.weight(0.22f))
                                    Text(s.matakuliah, fontSize = 11.sp, color = PurpleInk, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.32f))
                                    Text(s.kelas ?: "-", fontSize = 11.sp, color = MutedText, modifier = Modifier.weight(0.12f))
                                    Text(s.ruangan, fontSize = 11.sp, color = MutedText, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.18f))
                                }
                                if (idx < state.schedules.lastIndex) {
                                    HorizontalDivider(color = SubtleDivider)
                                }
                            }
                        }
                    }
                }
            }

            state.reminder?.let { rem ->
                Spacer(Modifier.height(18.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = LavenderLight,
                    border = BorderStroke(1.dp, LavenderBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = rem.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = PurpleInk
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = rem.message,
                            fontSize = 13.sp,
                            color = MutedText
                        )
                        Spacer(Modifier.height(14.dp))
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            FigmaPrimaryPillButton(
                                text = rem.actionLabel.ifBlank { "OK" },
                                onClick = {
                                    if (rem.actionRoute == "profile") {
                                        onReminderNavigateProfile()
                                    } else {
                                        onReminderNavigateAttendance()
                                    }
                                }
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun AttendanceListScreen(
    presensiViewModel: PresensiViewModel,
    onSelectBottomTab: (AsdosNavTab) -> Unit,
    onNavigateForm: (Int) -> Unit,
    onNavigateDetail: (Int) -> Unit
) {
    val state by presensiViewModel.uiState.collectAsState()
    var deleteTargetId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        presensiViewModel.loadPresensi()
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AsdosBottomNav(selectedTab = AsdosNavTab.ATTENDANCE, onSelect = onSelectBottomTab) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateForm(0) },
                containerColor = PurplePrimary,
                contentColor = WhiteBg,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah Presensi")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            FigmaScreenHeader(title = "Attendance")
            CompactSearchField(
                query = state.searchQuery,
                onQueryChange = { presensiViewModel.updateSearch(it) },
                placeholder = "Cari tanggal, mata kuliah, materi..."
            )
            Spacer(Modifier.height(12.dp))
            ErrorBanner(state.errorMessage)
            if (state.errorMessage != null) Spacer(Modifier.height(8.dp))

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
                            Text("Tanggal", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 12.sp, modifier = Modifier.weight(0.28f))
                            Text("MK", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 12.sp, modifier = Modifier.weight(0.32f))
                            Text("Action", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 12.sp, modifier = Modifier.weight(0.40f))
                        }
                        HorizontalDivider(color = SubtleDivider)
                        if (state.list.isEmpty()) {
                            EmptyStateView("Belum ada catatan presensi.")
                        } else {
                            state.list.forEachIndexed { idx, p ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp, horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(isoToDmy(p.tanggal), fontSize = 11.sp, color = PurpleInk, modifier = Modifier.weight(0.28f))
                                    Text(p.matakuliah, fontSize = 11.sp, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.32f))
                                    Box(modifier = Modifier.weight(0.40f)) {
                                        FigmaTableActionGroup(
                                            onEdit = { onNavigateForm(p.id) },
                                            onDelete = { deleteTargetId = p.id },
                                            onDetails = { onNavigateDetail(p.id) }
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
            Spacer(Modifier.height(80.dp))
        }
    }

    deleteTargetId?.let { id ->
        FigmaConfirmDialog(
            title = "Konfirmasi Hapus",
            message = "Anda yakin untuk Menghapus Presensi?",
            confirmText = "Hapus",
            isDestructive = false,
            onConfirm = {
                deleteTargetId = null
                presensiViewModel.deletePresensi(id)
            },
            onDismiss = { deleteTargetId = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceFormScreen(
    presensiId: Int,
    presensiViewModel: PresensiViewModel,
    onSelectBottomTab: (AsdosNavTab) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val state by presensiViewModel.uiState.collectAsState()

    var selectedJadwal by remember { mutableStateOf<JadwalDto?>(null) }
    var tanggalIso by remember { mutableStateOf("") }
    var materi by remember { mutableStateOf("") }
    var jamMasuk by remember { mutableStateOf("") }
    var jamKeluar by remember { mutableStateOf("") }
    var dynamicFields by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var showMkMenu by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var initialized by remember(presensiId) { mutableStateOf(false) }

    LaunchedEffect(presensiId) {
        presensiViewModel.clearMessages()
        presensiViewModel.loadFormDependencies(presensiId)
    }

    LaunchedEffect(state.selected, state.scheduleOptions) {
        if (!initialized && presensiId > 0 && state.selected != null) {
            val s = state.selected!!
            selectedJadwal = state.scheduleOptions.find { it.id == s.idJadwal }
            tanggalIso = s.tanggal.take(10)
            materi = s.materi
            jamMasuk = s.jamMasuk.take(5)
            jamKeluar = s.jamKeluar.take(5)
            dynamicFields = s.dynamicFields?.entries?.map { it.key to it.value } ?: emptyList()
            initialized = true
        } else if (!initialized && presensiId == 0 && state.scheduleOptions.isNotEmpty() && selectedJadwal == null) {
            selectedJadwal = state.scheduleOptions.firstOrNull()
            initialized = true
        }
    }

    val openDatePicker = {
        val cal = Calendar.getInstance()
        val parsed = PeriodDefaults.parseIsoDate(tanggalIso)
        DatePickerDialog(
            context,
            { _, year, month, day ->
                tanggalIso = PeriodDefaults.formatIsoDate(year, month, day)
                presensiViewModel.clearMessages()
            },
            parsed?.first ?: cal.get(Calendar.YEAR),
            parsed?.second ?: cal.get(Calendar.MONTH),
            parsed?.third ?: cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    val openTimePicker: (Boolean) -> Unit = { isMasuk ->
        val current = (if (isMasuk) jamMasuk else jamKeluar).split(":")
        val h = current.getOrNull(0)?.toIntOrNull() ?: 8
        val m = current.getOrNull(1)?.toIntOrNull() ?: 0
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                val formatted = String.format(java.util.Locale.US, "%02d:%02d", hourOfDay, minute)
                if (isMasuk) jamMasuk = formatted else jamKeluar = formatted
                presensiViewModel.clearMessages()
            },
            h,
            m,
            true
        ).show()
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AsdosBottomNav(selectedTab = AsdosNavTab.ATTENDANCE, onSelect = onSelectBottomTab) }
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
                title = "Presensi",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )

            ErrorBanner(state.errorMessage)

            FigmaLabeledField(
                label = "Tanggal",
                value = if (tanggalIso.isNotBlank()) isoToDmy(tanggalIso) else "",
                onValueChange = {},
                placeholder = "dd/mm/yyyy",
                readOnly = true,
                trailingIcon = { Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(18.dp)) },
                onClickReadOnly = openDatePicker
            )

            Column {
                Text("MK", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PurpleInk, modifier = Modifier.padding(bottom = 6.dp))
                ExposedDropdownMenuBox(
                    expanded = showMkMenu,
                    onExpandedChange = { showMkMenu = !showMkMenu }
                ) {
                    OutlinedTextField(
                        value = selectedJadwal?.let { "${it.matakuliah} (${it.hari} ${it.jamMasuk.take(5)})" } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        placeholder = { Text("Masukkan mata kuliah", fontSize = 13.sp, color = MutedText) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showMkMenu) },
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
                        expanded = showMkMenu,
                        onDismissRequest = { showMkMenu = false },
                        containerColor = WhiteBg
                    ) {
                        state.scheduleOptions.forEach { j ->
                            DropdownMenuItem(
                                text = { Text("${j.matakuliah} • ${j.hari} (${j.jamMasuk.take(5)}-${j.jamKeluar.take(5)})") },
                                onClick = {
                                    selectedJadwal = j
                                    showMkMenu = false
                                }
                            )
                        }
                    }
                }
            }

            FigmaLabeledField(
                label = "Materi",
                value = materi,
                onValueChange = { materi = it },
                placeholder = "Masukkan materi",
                singleLine = false,
                minLines = 3
            )

            selectedJadwal?.let { sch ->
                Text(
                    text = "Minimal Jam masuk sesuai jadwal: ${sch.jamMasuk.take(5)} WIB",
                    fontSize = 11.sp,
                    color = PurpleHeaderInk
                )
            }

            FigmaLabeledField(
                label = "Jam masuk",
                value = jamMasuk,
                onValueChange = {},
                placeholder = "HH:mm",
                readOnly = true,
                trailingIcon = { Icon(Icons.Filled.Schedule, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(18.dp)) },
                onClickReadOnly = { openTimePicker(true) }
            )

            FigmaLabeledField(
                label = "Jam keluar",
                value = jamKeluar,
                onValueChange = {},
                placeholder = "HH:mm",
                readOnly = true,
                trailingIcon = { Icon(Icons.Filled.Schedule, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(18.dp)) },
                onClickReadOnly = { openTimePicker(false) }
            )

            CollapsibleDynamicFieldsSection(
                fields = dynamicFields,
                onFieldsChange = { dynamicFields = it }
            )

            Spacer(Modifier.height(6.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                FigmaPrimaryPillButton(
                    text = "simpan",
                    isLoading = state.isLoading,
                    onClick = { showSaveDialog = true }
                )
            }
            Spacer(Modifier.height(20.dp))
        }
    }

    if (showSaveDialog) {
        FigmaConfirmDialog(
            title = "Konfirmasi",
            message = "Anda yakin untuk menyimpan Presensi?",
            confirmText = "Simpan",
            onConfirm = {
                showSaveDialog = false
                presensiViewModel.savePresensi(
                    presensiId = presensiId,
                    selectedSchedule = selectedJadwal,
                    tanggalIsoOrDmy = tanggalIso,
                    materi = materi,
                    jamMasuk = jamMasuk,
                    jamKeluar = jamKeluar,
                    dynamicFields = dynamicFields.toDynamicFieldsMap(),
                    onSaved = onNavigateBack
                )
            },
            onDismiss = { showSaveDialog = false }
        )
    }
}

@Composable
fun AttendanceDetailScreen(
    presensiId: Int,
    presensiViewModel: PresensiViewModel,
    onSelectBottomTab: (AsdosNavTab) -> Unit,
    onNavigateBack: () -> Unit
) {
    val state by presensiViewModel.uiState.collectAsState()

    LaunchedEffect(presensiId) {
        presensiViewModel.loadDetail(presensiId)
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AsdosBottomNav(selectedTab = AsdosNavTab.ATTENDANCE, onSelect = onSelectBottomTab) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 18.dp)
                .verticalScroll(rememberScrollState())
        ) {
            FigmaScreenHeader(
                title = "Detail Presensi",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
            ErrorBanner(state.errorMessage)
            if (state.isLoading) {
                LoadingBox()
            } else {
                state.selected?.let { p ->
                    val rows = buildList {
                        add("Tanggal" to isoToDmy(p.tanggal))
                        add("MK" to p.matakuliah)
                        add("Materi" to p.materi)
                        add("Jam masuk" to "${p.jamMasuk.take(5)} WIB")
                        add("Jam keluar" to "${p.jamKeluar.take(5)} WIB")
                        p.dynamicFields?.forEach { (k, v) -> add(k to v) }
                    }
                    FigmaDetailCard(rows = rows)
                }
            }
        }
    }
}

@Composable
fun ProfileViewScreen(
    profileViewModel: ProfileViewModel,
    onSelectBottomTab: (AsdosNavTab) -> Unit,
    onNavigateEdit: () -> Unit,
    onConfirmLogout: () -> Unit
) {
    val state by profileViewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        profileViewModel.loadProfile()
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AsdosBottomNav(selectedTab = AsdosNavTab.PROFILE, onSelect = onSelectBottomTab) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FigmaScreenHeader(
                title = "Profile",
                trailing = {
                    Surface(
                        onClick = onNavigateEdit,
                        color = LavenderSurface,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Edit",
                            color = PurpleInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                        )
                    }
                }
            )

            ErrorBanner(state.errorMessage)
            if (state.isLoading && state.user == null) {
                LoadingBox()
            } else {
                Spacer(Modifier.height(10.dp))
                ProfileAvatarCircle(fotoUrl = state.user?.fotoProfilUrl, size = 116.dp)
                Spacer(Modifier.height(10.dp))
                state.user?.status?.let { st ->
                    StatusBadge(status = st)
                    Spacer(Modifier.height(18.dp))
                } ?: Spacer(Modifier.height(18.dp))

                FigmaDetailCard(
                    rows = listOf(
                        "Nama" to (state.user?.nama ?: "—"),
                        "Telegram" to (state.user?.telegramId ?: "—")
                    )
                )

                Spacer(Modifier.height(28.dp))
                // Resolved OI-01: Log Out placement for Asdos/Instruktur with confirmation pop-up
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    FigmaLogoutPillButton(onClick = { showLogoutDialog = true })
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showLogoutDialog) {
        FigmaConfirmDialog(
            title = "Konfirmasi Log Out",
            message = "Anda yakin untuk keluar dari akun?",
            confirmText = "Log Out",
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                onConfirmLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
fun ProfileEditScreen(
    profileViewModel: ProfileViewModel,
    onSelectBottomTab: (AsdosNavTab) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val state by profileViewModel.uiState.collectAsState()

    var nama by remember { mutableStateOf("") }
    var telegramId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var pickedPhoto by remember { mutableStateOf<PickedFilePayload?>(null) }
    var dynamicFields by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var showConfirmSave by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<UiText?>(null) }
    var initialized by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            ContentUriHelper.readUriBytes(context, uri, "profile_photo.jpg", "image/jpeg")
                .onSuccess {
                    pickedPhoto = it
                    localError = null
                }
                .onFailure { localError = it.message?.let(UiText::DynamicString) }
        }
    }

    LaunchedEffect(Unit) {
        profileViewModel.clearMessages()
        profileViewModel.loadProfile()
    }

    LaunchedEffect(state.user) {
        if (!initialized && state.user != null) {
            val u = state.user!!
            nama = u.nama
            telegramId = u.telegramId ?: ""
            dynamicFields = u.dynamicFields?.entries?.map { it.key to it.value } ?: emptyList()
            initialized = true
        }
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AsdosBottomNav(selectedTab = AsdosNavTab.PROFILE, onSelect = onSelectBottomTab) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FigmaScreenHeader(
                title = "Profile",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )

            ErrorBanner(localError ?: state.errorMessage)
            Spacer(Modifier.height(8.dp))

            ProfileAvatarCircle(
                fotoUrl = state.user?.fotoProfilUrl,
                previewBytes = pickedPhoto?.bytes,
                size = 116.dp
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { imagePicker.launch("image/*") },
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, LavenderBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = WhiteBg)
            ) {
                Text("unggah", color = PurplePrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
            if (pickedPhoto != null) {
                Text(
                    text = "Terpilih: ${pickedPhoto!!.fileName}",
                    fontSize = 11.sp,
                    color = PurpleHeaderInk,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(Modifier.height(20.dp))
            FigmaLabeledField(
                label = "Password",
                value = password,
                onValueChange = { password = it },
                placeholder = "Masukkan password (kosongkan jika tetap)",
                isPassword = true
            )
            Spacer(Modifier.height(12.dp))
            FigmaLabeledField(
                label = "Telegram",
                value = telegramId,
                onValueChange = { telegramId = it },
                placeholder = "@username"
            )
            Spacer(Modifier.height(12.dp))
            FigmaLabeledField(
                label = "Nama",
                value = nama,
                onValueChange = { nama = it },
                placeholder = "Masukkan nama"
            )
            Spacer(Modifier.height(14.dp))
            CollapsibleDynamicFieldsSection(
                fields = dynamicFields,
                onFieldsChange = { dynamicFields = it }
            )

            Spacer(Modifier.height(22.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                FigmaPrimaryPillButton(
                    text = "Ubah",
                    isLoading = state.isLoading,
                    onClick = { showConfirmSave = true }
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showConfirmSave) {
        FigmaConfirmDialog(
            title = "Konfirmasi perubahan",
            message = "Anda yakin untuk menyimpan perubahan?",
            confirmText = "Simpan",
            onConfirm = {
                showConfirmSave = false
                profileViewModel.saveProfile(
                    nama = nama,
                    telegramId = telegramId,
                    password = password,
                    photo = pickedPhoto,
                    dynamicFields = dynamicFields.toDynamicFieldsMap(),
                    onSuccess = onNavigateBack
                )
            },
            onDismiss = { showConfirmSave = false }
        )
    }
}
