package com.example.presenmuh.ui.view.asisten

import android.app.DatePickerDialog
import android.app.TimePickerDialog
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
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
import java.util.Locale

@Composable
fun AsdosDashboardScreen(
    dashboardViewModel: DashboardViewModel,
    onSelectBottomTab: (AsdosNavTab) -> Unit,
    onReminderNavigateProfile: () -> Unit,
    onReminderNavigateAttendance: () -> Unit
) {
    val state by dashboardViewModel.asdosState.collectAsState()
    val shortDash = stringResource(R.string.short_dash)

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
                .padding(horizontal = Dimens.SpaceLg)
                .verticalScroll(rememberScrollState())
        ) {
            FigmaScreenHeader(title = stringResource(R.string.title_asdos_dashboard))
            ErrorBanner(state.errorMessage)
            if (state.errorMessage != null) Spacer(Modifier.height(Dimens.Space10))

            if (state.isLoading && state.schedules.isEmpty()) {
                LoadingBox()
            } else {
                Surface(
                    shape = RoundedCornerShape(Dimens.RadiusCard),
                    border = BorderStroke(Dimens.StrokeHairline, LavenderBorder),
                    color = WhiteBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(LavenderSurface)
                                .padding(vertical = Dimens.Space10, horizontal = Dimens.SpaceMd)
                        ) {
                            Text(stringResource(R.string.col_hari), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.weight(0.16f))
                            Text(stringResource(R.string.col_jam), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.weight(0.22f))
                            Text(stringResource(R.string.col_mata_kuliah), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.weight(0.32f))
                            Text(stringResource(R.string.col_kelas_short), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.weight(0.12f))
                            Text(stringResource(R.string.col_ruangan), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.weight(0.18f))
                        }
                        HorizontalDivider(color = SubtleDivider)
                        if (state.schedules.isEmpty()) {
                            EmptyStateView(stringResource(R.string.asdos_schedule_empty))
                        } else {
                            state.schedules.forEachIndexed { idx, s ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = Dimens.Space10, horizontal = Dimens.SpaceMd),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(s.hari, fontSize = Dimens.TextXs, color = PurpleInk, modifier = Modifier.weight(0.16f))
                                    Text(
                                        stringResource(
                                            R.string.time_range_fmt,
                                            s.jamMasuk.take(AppConstants.Bounds.TIME_HH_MM_LEN),
                                            s.jamKeluar.take(AppConstants.Bounds.TIME_HH_MM_LEN)
                                        ),
                                        fontSize = Dimens.TextXxs,
                                        color = MutedText,
                                        modifier = Modifier.weight(0.22f)
                                    )
                                    Text(s.matakuliah, fontSize = Dimens.TextXs, color = PurpleInk, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.32f))
                                    Text(s.kelas ?: shortDash, fontSize = Dimens.TextXs, color = MutedText, modifier = Modifier.weight(0.12f))
                                    Text(s.ruangan, fontSize = Dimens.TextXs, color = MutedText, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.18f))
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
                Spacer(Modifier.height(Dimens.Space18))
                Surface(
                    shape = RoundedCornerShape(Dimens.RadiusLg),
                    color = LavenderLight,
                    border = BorderStroke(Dimens.StrokeHairline, LavenderBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(Dimens.SpaceLg)) {
                        Text(
                            text = rem.title.ifBlank { stringResource(R.string.reminder_default_title) },
                            fontSize = Dimens.TextSubtitle,
                            fontWeight = FontWeight.Bold,
                            color = PurpleInk
                        )
                        Spacer(Modifier.height(Dimens.SpaceSm))
                        Text(
                            text = rem.message,
                            fontSize = Dimens.TextMd,
                            color = MutedText
                        )
                        Spacer(Modifier.height(Dimens.Space14))
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                            FigmaPrimaryPillButton(
                                text = rem.actionLabel.ifBlank { stringResource(R.string.action_ok) },
                                onClick = {
                                    if (rem.actionRoute == AppConstants.ReminderRoutes.PROFILE) {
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
            Spacer(Modifier.height(Dimens.Space24))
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
                shape = RoundedCornerShape(Dimens.RadiusLg)
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_add_presensi))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Dimens.SpaceLg)
                .verticalScroll(rememberScrollState())
        ) {
            FigmaScreenHeader(title = stringResource(R.string.title_asdos_attendance))
            CompactSearchField(
                query = state.searchQuery,
                onQueryChange = { presensiViewModel.updateSearch(it) },
                placeholder = stringResource(R.string.attendance_search_hint)
            )
            Spacer(Modifier.height(Dimens.Space12))
            ErrorBanner(state.errorMessage)
            if (state.errorMessage != null) Spacer(Modifier.height(Dimens.SpaceMd))

            if (state.isLoading && state.list.isEmpty()) {
                LoadingBox()
            } else {
                Surface(
                    shape = RoundedCornerShape(Dimens.RadiusCard),
                    border = BorderStroke(Dimens.StrokeHairline, LavenderBorder),
                    color = WhiteBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(LavenderSurface)
                                .padding(vertical = Dimens.Space10, horizontal = Dimens.Space10)
                        ) {
                            Text(stringResource(R.string.col_tanggal), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextSm, modifier = Modifier.weight(0.28f))
                            Text(stringResource(R.string.col_mk_short), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextSm, modifier = Modifier.weight(0.32f))
                            Text(stringResource(R.string.col_action), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextSm, modifier = Modifier.weight(0.40f))
                        }
                        HorizontalDivider(color = SubtleDivider)
                        if (state.list.isEmpty()) {
                            EmptyStateView(stringResource(R.string.attendance_empty))
                        } else {
                            state.list.forEachIndexed { idx, p ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = Dimens.SpaceMd, horizontal = Dimens.Space10),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(PeriodDefaults.isoToDmy(p.tanggal), fontSize = Dimens.TextXs, color = PurpleInk, modifier = Modifier.weight(0.28f))
                                    Text(p.matakuliah, fontSize = Dimens.TextXs, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.32f))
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
            Spacer(Modifier.height(Dimens.SpaceFabBottom))
        }
    }

    deleteTargetId?.let { id ->
        FigmaConfirmDialog(
            title = stringResource(R.string.dialog_delete_title),
            message = stringResource(R.string.dialog_delete_presensi_msg),
            confirmText = stringResource(R.string.action_hapus),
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
            tanggalIso = s.tanggal.take(AppConstants.Bounds.ISO_DATE_LEN)
            materi = s.materi
            jamMasuk = s.jamMasuk.take(AppConstants.Bounds.TIME_HH_MM_LEN)
            jamKeluar = s.jamKeluar.take(AppConstants.Bounds.TIME_HH_MM_LEN)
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
        val current = (if (isMasuk) jamMasuk else jamKeluar).split(AppConstants.Format.TIME_SEPARATOR)
        val h = current.getOrNull(0)?.toIntOrNull() ?: AppConstants.Bounds.DEFAULT_PICKER_HOUR
        val m = current.getOrNull(1)?.toIntOrNull() ?: AppConstants.Bounds.DEFAULT_PICKER_MINUTE
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                val formatted = String.format(Locale.US, AppConstants.Format.TIME_FORMAT, hourOfDay, minute)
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
                .padding(horizontal = Dimens.Space18)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12)
        ) {
            FigmaScreenHeader(
                title = stringResource(R.string.title_asdos_presensi_form),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )

            ErrorBanner(state.errorMessage)

            FigmaLabeledField(
                label = stringResource(R.string.label_tanggal),
                value = if (tanggalIso.isNotBlank()) PeriodDefaults.isoToDmy(tanggalIso) else "",
                onValueChange = {},
                placeholder = stringResource(R.string.hint_date_dmy),
                readOnly = true,
                trailingIcon = {
                    Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(Dimens.IconMd))
                },
                onClickReadOnly = openDatePicker
            )

            Column {
                Text(
                    stringResource(R.string.label_mk),
                    fontSize = Dimens.TextMd,
                    fontWeight = FontWeight.SemiBold,
                    color = PurpleInk,
                    modifier = Modifier.padding(bottom = Dimens.SpaceSm)
                )
                ExposedDropdownMenuBox(
                    expanded = showMkMenu,
                    onExpandedChange = { showMkMenu = !showMkMenu }
                ) {
                    OutlinedTextField(
                        value = selectedJadwal?.let {
                            stringResource(
                                R.string.mk_option_selected_fmt,
                                it.matakuliah,
                                it.hari,
                                it.jamMasuk.take(AppConstants.Bounds.TIME_HH_MM_LEN)
                            )
                        } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        placeholder = { Text(stringResource(R.string.hint_select_mk), fontSize = Dimens.TextMd, color = MutedText) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showMkMenu) },
                        shape = RoundedCornerShape(Dimens.RadiusField),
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
                                text = {
                                    Text(
                                        stringResource(
                                            R.string.mk_option_dropdown_fmt,
                                            j.matakuliah,
                                            j.hari,
                                            j.jamMasuk.take(AppConstants.Bounds.TIME_HH_MM_LEN),
                                            j.jamKeluar.take(AppConstants.Bounds.TIME_HH_MM_LEN)
                                        )
                                    )
                                },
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
                label = stringResource(R.string.label_materi),
                value = materi,
                onValueChange = { materi = it },
                placeholder = stringResource(R.string.hint_materi),
                singleLine = false,
                minLines = 3
            )

            selectedJadwal?.let { sch ->
                Text(
                    text = stringResource(
                        R.string.label_min_jam_masuk_fmt,
                        sch.jamMasuk.take(AppConstants.Bounds.TIME_HH_MM_LEN)
                    ),
                    fontSize = Dimens.TextXs,
                    color = PurpleHeaderInk
                )
            }

            FigmaLabeledField(
                label = stringResource(R.string.label_jam_masuk),
                value = jamMasuk,
                onValueChange = {},
                placeholder = stringResource(R.string.hint_time_hhmm),
                readOnly = true,
                trailingIcon = {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(Dimens.IconMd))
                },
                onClickReadOnly = { openTimePicker(true) }
            )

            FigmaLabeledField(
                label = stringResource(R.string.label_jam_keluar),
                value = jamKeluar,
                onValueChange = {},
                placeholder = stringResource(R.string.hint_time_hhmm),
                readOnly = true,
                trailingIcon = {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(Dimens.IconMd))
                },
                onClickReadOnly = { openTimePicker(false) }
            )

            CollapsibleDynamicFieldsSection(
                fields = dynamicFields,
                onFieldsChange = { dynamicFields = it }
            )

            Spacer(Modifier.height(Dimens.SpaceSm))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                FigmaPrimaryPillButton(
                    text = stringResource(R.string.action_save_lower),
                    isLoading = state.isLoading,
                    onClick = { showSaveDialog = true }
                )
            }
            Spacer(Modifier.height(Dimens.Space20))
        }
    }

    if (showSaveDialog) {
        FigmaConfirmDialog(
            title = stringResource(R.string.confirm_title),
            message = stringResource(R.string.dialog_save_presensi_msg),
            confirmText = stringResource(R.string.action_save),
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
                .padding(horizontal = Dimens.Space18)
                .verticalScroll(rememberScrollState())
        ) {
            FigmaScreenHeader(
                title = stringResource(R.string.title_asdos_presensi_detail),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
            ErrorBanner(state.errorMessage)
            if (state.isLoading) {
                LoadingBox()
            } else {
                state.selected?.let { p ->
                    val rows = listOf(
                        stringResource(R.string.label_tanggal) to PeriodDefaults.isoToDmy(p.tanggal),
                        stringResource(R.string.label_mk) to p.matakuliah,
                        stringResource(R.string.label_materi) to p.materi,
                        stringResource(R.string.label_jam_masuk) to stringResource(
                            R.string.time_wib_fmt,
                            p.jamMasuk.take(AppConstants.Bounds.TIME_HH_MM_LEN)
                        ),
                        stringResource(R.string.label_jam_keluar) to stringResource(
                            R.string.time_wib_fmt,
                            p.jamKeluar.take(AppConstants.Bounds.TIME_HH_MM_LEN)
                        )
                    ) + (p.dynamicFields?.entries?.map { it.key to it.value } ?: emptyList())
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
    val dashEmpty = stringResource(R.string.dash_empty)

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
                .padding(horizontal = Dimens.Space20)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FigmaScreenHeader(
                title = stringResource(R.string.title_asdos_profile),
                trailing = {
                    Surface(
                        onClick = onNavigateEdit,
                        color = LavenderSurface,
                        shape = RoundedCornerShape(Dimens.RadiusPill)
                    ) {
                        Text(
                            text = stringResource(R.string.action_edit),
                            color = PurpleInk,
                            fontSize = Dimens.TextMd,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = Dimens.SpaceLg, vertical = Dimens.SpaceSm)
                        )
                    }
                }
            )

            ErrorBanner(state.errorMessage)
            if (state.isLoading && state.user == null) {
                LoadingBox()
            } else {
                Spacer(Modifier.height(Dimens.Space10))
                ProfileAvatarCircle(fotoUrl = state.user?.fotoProfilUrl, size = Dimens.SizeAvatarLg)
                Spacer(Modifier.height(Dimens.Space10))
                state.user?.status?.let { st ->
                    StatusBadge(status = st)
                    Spacer(Modifier.height(Dimens.Space18))
                } ?: Spacer(Modifier.height(Dimens.Space18))

                FigmaDetailCard(
                    rows = listOf(
                        stringResource(R.string.label_name) to (state.user?.nama ?: dashEmpty),
                        stringResource(R.string.label_telegram) to (state.user?.telegramId ?: dashEmpty)
                    )
                )

                Spacer(Modifier.height(Dimens.Space28))
                // Resolved OI-01: Log Out placement for Asdos/Instruktur with confirmation pop-up
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    FigmaLogoutPillButton(onClick = { showLogoutDialog = true })
                }
            }
            Spacer(Modifier.height(Dimens.Space24))
        }
    }

    if (showLogoutDialog) {
        FigmaConfirmDialog(
            title = stringResource(R.string.dialog_logout_title),
            message = stringResource(R.string.dialog_logout_msg),
            confirmText = stringResource(R.string.action_logout),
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
            ContentUriHelper.readUriBytes(
                context,
                uri,
                AppConstants.Network.PHOTO_DEFAULT_NAME,
                AppConstants.Network.IMAGE_JPEG_MIME
            )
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
                .padding(horizontal = Dimens.Space20)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FigmaScreenHeader(
                title = stringResource(R.string.title_asdos_profile_edit),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )

            ErrorBanner(localError ?: state.errorMessage)
            Spacer(Modifier.height(Dimens.SpaceMd))

            ProfileAvatarCircle(
                fotoUrl = state.user?.fotoProfilUrl,
                previewBytes = pickedPhoto?.bytes,
                size = Dimens.SizeAvatarLg
            )
            Spacer(Modifier.height(Dimens.Space12))
            OutlinedButton(
                onClick = { imagePicker.launch(AppConstants.Network.IMAGE_PICKER_MIME) },
                shape = RoundedCornerShape(Dimens.RadiusPill),
                border = BorderStroke(Dimens.StrokeHairline, LavenderBorder),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = WhiteBg)
            ) {
                Text(
                    stringResource(R.string.action_upload_photo),
                    color = PurplePrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = Dimens.TextMd
                )
            }
            if (pickedPhoto != null) {
                Text(
                    text = stringResource(R.string.label_selected_photo_fmt, pickedPhoto!!.fileName),
                    fontSize = Dimens.TextXs,
                    color = PurpleHeaderInk,
                    modifier = Modifier.padding(top = Dimens.SpaceXs)
                )
            }

            Spacer(Modifier.height(Dimens.Space20))
            FigmaLabeledField(
                label = stringResource(R.string.label_password),
                value = password,
                onValueChange = { password = it },
                placeholder = stringResource(R.string.hint_password_keep),
                isPassword = true
            )
            Spacer(Modifier.height(Dimens.Space12))
            FigmaLabeledField(
                label = stringResource(R.string.label_telegram),
                value = telegramId,
                onValueChange = { telegramId = it },
                placeholder = stringResource(R.string.hint_telegram)
            )
            Spacer(Modifier.height(Dimens.Space12))
            FigmaLabeledField(
                label = stringResource(R.string.label_name),
                value = nama,
                onValueChange = { nama = it },
                placeholder = stringResource(R.string.hint_name)
            )
            Spacer(Modifier.height(Dimens.Space14))
            CollapsibleDynamicFieldsSection(
                fields = dynamicFields,
                onFieldsChange = { dynamicFields = it }
            )

            Spacer(Modifier.height(Dimens.Space22))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                FigmaPrimaryPillButton(
                    text = stringResource(R.string.action_change),
                    isLoading = state.isLoading,
                    onClick = { showConfirmSave = true }
                )
            }
            Spacer(Modifier.height(Dimens.Space24))
        }
    }

    if (showConfirmSave) {
        FigmaConfirmDialog(
            title = stringResource(R.string.dialog_confirm_save_title),
            message = stringResource(R.string.dialog_confirm_save_msg),
            confirmText = stringResource(R.string.action_save),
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
