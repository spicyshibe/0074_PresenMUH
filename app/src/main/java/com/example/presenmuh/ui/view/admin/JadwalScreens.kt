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
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.ContentUriHelper
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.data.local.ValidationHelpers
import com.example.presenmuh.ui.common.UiText
import com.example.presenmuh.ui.components.*
import com.example.presenmuh.ui.theme.*
import com.example.presenmuh.ui.viewmodel.JadwalViewModel
import java.util.Locale

@Composable
fun ManageJadwalScreen(
    viewModel: JadwalViewModel,
    onSelectBottomTab: (AdminNavTab) -> Unit,
    onNavigateForm: (Int) -> Unit,
    onNavigateDetail: (Int) -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val shortDash = stringResource(R.string.short_dash)
    var deleteId by remember { mutableStateOf<Int?>(null) }
    var showCsvDialog by remember { mutableStateOf(false) }
    var pickedCsv by remember { mutableStateOf<PickedFilePayload?>(null) }
    var csvLocalError by remember { mutableStateOf<UiText?>(null) }

    val csvPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            ContentUriHelper.readUriBytes(
                context,
                uri,
                AppConstants.Export.CSV_DEFAULT_JADWAL,
                AppConstants.Network.CSV_PICKER_MIME
            )
                .onSuccess {
                    pickedCsv = it
                    csvLocalError = null
                }
                .onFailure { csvLocalError = it.message?.let(UiText::DynamicString) }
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
                    .padding(horizontal = Dimens.SpaceLg)
                    .verticalScroll(rememberScrollState())
            ) {
                FigmaScreenHeader(title = stringResource(R.string.title_manage_jadwal))
                CompactSearchField(
                    query = state.searchQuery,
                    onQueryChange = { viewModel.updateSearch(it) },
                    placeholder = stringResource(R.string.jadwal_search_hint)
                )
                Spacer(Modifier.height(Dimens.Space12))
                ErrorBanner(csvLocalError ?: state.errorMessage)
                SuccessBanner(state.successMessage)
                if (state.successMessage != null) {
                    Spacer(Modifier.height(Dimens.SpaceMd))
                }

                if (state.isLoading && state.jadwalList.isEmpty()) {
                    LoadingBox()
                } else {
                    Surface(
                        shape = RoundedCornerShape(Dimens.RadiusCard),
                        border = BorderStroke(Dimens.StrokeHairline, LavenderBorder),
                        color = WhiteBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            Row(
                                modifier = Modifier
                                    .width(Dimens.TableJadwalWidth)
                                    .background(LavenderSurface)
                                    .padding(vertical = Dimens.Space10, horizontal = Dimens.Space10)
                            ) {
                                Text(stringResource(R.string.col_hari), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.width(Dimens.ColJadwalHari))
                                Text(stringResource(R.string.col_jam), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.width(Dimens.ColJadwalJam))
                                Text(stringResource(R.string.col_mata_kuliah), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.width(Dimens.ColJadwalMk))
                                Text(stringResource(R.string.col_kelas_short), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.width(Dimens.ColJadwalKelas))
                                Text(stringResource(R.string.col_ruangan), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.width(Dimens.ColJadwalRuangan))
                                Text(stringResource(R.string.col_action), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.width(Dimens.ColJadwalAction))
                            }
                            HorizontalDivider(color = SubtleDivider, modifier = Modifier.width(Dimens.TableJadwalWidth))
                            if (state.jadwalList.isEmpty()) {
                                Box(modifier = Modifier.width(Dimens.WidthEmptyTable)) {
                                    EmptyStateView(stringResource(R.string.jadwal_empty))
                                }
                            } else {
                                state.jadwalList.forEachIndexed { idx, j ->
                                    Row(
                                        modifier = Modifier
                                            .width(Dimens.TableJadwalWidth)
                                            .padding(vertical = Dimens.SpaceMd, horizontal = Dimens.Space10),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(j.hari, fontSize = Dimens.TextXs, color = PurpleInk, modifier = Modifier.width(Dimens.ColJadwalHari))
                                        Text(
                                            stringResource(
                                                R.string.time_range_fmt,
                                                j.jamMasuk.take(AppConstants.Bounds.TIME_HH_MM_LEN),
                                                j.jamKeluar.take(AppConstants.Bounds.TIME_HH_MM_LEN)
                                            ),
                                            fontSize = Dimens.TextXs,
                                            color = MutedText,
                                            modifier = Modifier.width(Dimens.ColJadwalJam)
                                        )
                                        Text(j.matakuliah, fontSize = Dimens.TextXs, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(Dimens.ColJadwalMk))
                                        Text(j.kelas ?: shortDash, fontSize = Dimens.TextXs, color = MutedText, modifier = Modifier.width(Dimens.ColJadwalKelas))
                                        Text(j.ruangan, fontSize = Dimens.TextXs, color = MutedText, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(Dimens.ColJadwalRuangan))
                                        Box(modifier = Modifier.width(Dimens.ColJadwalAction)) {
                                            FigmaTableActionGroup(
                                                onEdit = { onNavigateForm(j.id) },
                                                onDelete = { deleteId = j.id },
                                                onDetails = { onNavigateDetail(j.id) }
                                            )
                                        }
                                    }
                                    if (idx < state.jadwalList.lastIndex) {
                                        HorizontalDivider(color = SubtleDivider, modifier = Modifier.width(Dimens.TableJadwalWidth))
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(Dimens.SpaceDoubleFabBottom))
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(Dimens.SpaceLg),
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space10),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FigmaPrimaryPillButton(
                    text = stringResource(R.string.action_upload_csv),
                    onClick = {
                        pickedCsv = null
                        showCsvDialog = true
                    }
                )
                FloatingActionButton(
                    onClick = { onNavigateForm(0) },
                    containerColor = PurplePrimary,
                    contentColor = WhiteBg,
                    shape = RoundedCornerShape(Dimens.RadiusLg)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_add_jadwal))
                }
            }
        }
    }

    deleteId?.let { id ->
        FigmaConfirmDialog(
            title = stringResource(R.string.dialog_delete_title),
            message = stringResource(R.string.dialog_delete_jadwal_msg),
            confirmText = stringResource(R.string.action_hapus),
            onConfirm = {
                deleteId = null
                viewModel.deleteJadwal(id)
            },
            onDismiss = { deleteId = null }
        )
    }

    if (showCsvDialog) {
        FigmaCsvUploadDialog(
            fieldLabel = stringResource(R.string.csv_field_jadwal),
            selectedFileName = pickedCsv?.fileName,
            isLoading = state.isLoading,
            onPickFile = { csvPicker.launch(AppConstants.Network.CSV_PICKER_MIMES) },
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
fun JadwalFormScreen(
    jadwalId: Int,
    viewModel: JadwalViewModel,
    onSelectBottomTab: (AdminNavTab) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val hariOptions = stringArrayResource(R.array.hari_options).toList()
    val ruanganOptions = stringArrayResource(R.array.ruangan_options).toList()
    val kelasOptions = stringArrayResource(R.array.kelas_options).toList()
    val scrollState = rememberScrollState()

    var hari by remember(jadwalId) { mutableStateOf(hariOptions.firstOrNull().orEmpty()) }
    var selectedMkId by remember { mutableStateOf<Int?>(null) }
    var jamMasuk by remember { mutableStateOf("") }
    var jamKeluar by remember { mutableStateOf("") }
    var ruangan by remember { mutableStateOf("") }
    var kelas by remember { mutableStateOf("") }
    var selectedInstrukturId by remember { mutableStateOf<Int?>(null) }
    var selectedAsistenIds by remember { mutableStateOf<List<Int>>(emptyList()) }
    var deskripsi by remember { mutableStateOf("") }

    var showAsistenDialog by remember { mutableStateOf(false) }
    var showConfirmSave by remember { mutableStateOf(false) }
    var initialized by remember(jadwalId) { mutableStateOf(false) }

    LaunchedEffect(jadwalId) {
        viewModel.clearMessages()
        viewModel.loadFormDependencies(jadwalId)
    }

    LaunchedEffect(state.errorMessage) {
        if (state.errorMessage != null) {
            scrollState.animateScrollTo(0)
        }
    }

    LaunchedEffect(state.selectedJadwal) {
        if (!initialized && jadwalId > 0 && state.selectedJadwal != null) {
            val j = state.selectedJadwal!!
            hari = j.hari
            selectedMkId = j.idMatakuliah
            jamMasuk = j.jamMasuk.take(AppConstants.Bounds.TIME_HH_MM_LEN)
            jamKeluar = j.jamKeluar.take(AppConstants.Bounds.TIME_HH_MM_LEN)
            ruangan = j.ruangan
            kelas = j.kelas ?: ""
            selectedInstrukturId = j.idInstruktur
            selectedAsistenIds = j.asistenIds
            deskripsi = ValidationHelpers.extractDeskripsi(j.dynamicFields)
            initialized = true
        }
    }

    val openTimePicker: (Boolean) -> Unit = { isMasuk ->
        val cur = (if (isMasuk) jamMasuk else jamKeluar).split(AppConstants.Format.TIME_SEPARATOR)
        val h = cur.getOrNull(0)?.toIntOrNull() ?: AppConstants.Bounds.DEFAULT_PICKER_HOUR
        val m = cur.getOrNull(1)?.toIntOrNull() ?: AppConstants.Bounds.DEFAULT_PICKER_MINUTE
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                val fmt = String.format(Locale.US, AppConstants.Format.TIME_FORMAT, hourOfDay, minute)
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
                .formImeScroll(innerPadding, scrollState)
                .padding(horizontal = Dimens.Space18),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12)
        ) {
            FigmaScreenHeader(
                title = stringResource(R.string.title_form_jadwal),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )

            ErrorBanner(state.errorMessage)

            FigmaDropdownField(
                label = stringResource(R.string.col_hari),
                selectedText = hari,
                placeholder = "",
                options = hariOptions,
                optionLabel = { it },
                onSelect = { hari = it }
            )

            val mkLabel = state.matakuliahOptions.find { it.id == selectedMkId }?.let {
                stringResource(R.string.mk_short_fmt, it.namaMatakuliah, it.semester)
            } ?: ""
            FigmaDropdownField(
                label = stringResource(R.string.col_mata_kuliah),
                selectedText = mkLabel,
                placeholder = stringResource(R.string.hint_select_matakuliah),
                options = state.matakuliahOptions,
                optionLabel = { mk ->
                    context.getString(R.string.mk_full_fmt, mk.namaMatakuliah, mk.semester, mk.tahunAjaran)
                },
                onSelect = { selectedMkId = it.id }
            )

            // Side-by-side Jam masuk & Jam keluar matching Figma 21_admin_form_jadwal
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                FigmaLabeledField(
                    label = stringResource(R.string.label_jam_masuk),
                    value = jamMasuk,
                    onValueChange = {},
                    placeholder = stringResource(R.string.hint_time_hhmm),
                    readOnly = true,
                    trailingIcon = {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = MutedText, modifier = Modifier.size(Dimens.IconMd))
                    },
                    onClickReadOnly = { openTimePicker(true) },
                    modifier = Modifier.weight(1f)
                )
                FigmaLabeledField(
                    label = stringResource(R.string.label_jam_keluar),
                    value = jamKeluar,
                    onValueChange = {},
                    placeholder = stringResource(R.string.hint_time_hhmm),
                    readOnly = true,
                    trailingIcon = {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = MutedText, modifier = Modifier.size(Dimens.IconMd))
                    },
                    onClickReadOnly = { openTimePicker(false) },
                    modifier = Modifier.weight(1f)
                )
            }

            FigmaDropdownField(
                label = stringResource(R.string.col_ruangan),
                selectedText = ruangan,
                placeholder = stringResource(R.string.hint_select_ruangan),
                options = ruanganOptions,
                optionLabel = { it },
                onSelect = { ruangan = it }
            )

            FigmaDropdownField(
                label = stringResource(R.string.col_kelas),
                selectedText = kelas,
                placeholder = stringResource(R.string.hint_select_kelas),
                options = kelasOptions,
                optionLabel = { it },
                onSelect = { kelas = it }
            )

            val instLabel = state.instrukturOptions.find { it.id == selectedInstrukturId }?.nama ?: ""
            FigmaDropdownField(
                label = stringResource(R.string.label_nama_instruktur),
                selectedText = instLabel,
                placeholder = stringResource(R.string.hint_select_instruktur),
                options = state.instrukturOptions,
                optionLabel = { it.nama },
                onSelect = { selectedInstrukturId = it.id }
            )

            // Nama Asisten (multi-select)
            val asistenLabel = state.asistenOptions
                .filter { it.id in selectedAsistenIds }
                .joinToString(", ") { it.nama }
            FigmaLabeledField(
                label = stringResource(R.string.label_nama_asisten),
                value = asistenLabel,
                onValueChange = {},
                placeholder = stringResource(R.string.hint_select_asisten),
                readOnly = true,
                trailingIcon = { Icon(Icons.Filled.ExpandMore, contentDescription = null, tint = MutedText) },
                onClickReadOnly = { showAsistenDialog = true }
            )

            val deskripsiErr = if (!ValidationHelpers.isDeskripsiLengthValid(deskripsi)) {
                stringResource(R.string.err_deskripsi_length_fmt, AppConstants.Bounds.MAX_DESKRIPSI_LENGTH)
            } else null
            FigmaDeskripsiField(
                value = deskripsi,
                onValueChange = { deskripsi = it },
                errorText = deskripsiErr
            )

            Spacer(Modifier.height(Dimens.SpaceSm))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                FigmaPrimaryPillButton(
                    text = stringResource(R.string.action_save),
                    isLoading = state.isLoading,
                    onClick = { showConfirmSave = true }
                )
            }
            Spacer(Modifier.height(Dimens.Space20))
        }
    }

    if (showConfirmSave) {
        FigmaConfirmDialog(
            title = stringResource(R.string.confirm_title),
            message = stringResource(R.string.dialog_save_jadwal_msg),
            confirmText = stringResource(R.string.action_save),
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
                    deskripsi = deskripsi,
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
            shape = RoundedCornerShape(Dimens.RadiusDialog),
            title = {
                Text(stringResource(R.string.dialog_pick_asisten_title), fontWeight = FontWeight.Bold, color = PurpleInk)
            },
            text = {
                Column(modifier = Modifier.heightIn(max = Dimens.DialogMaxHeightMd).verticalScroll(rememberScrollState())) {
                    if (state.asistenOptions.isEmpty()) {
                        Text(stringResource(R.string.dialog_pick_asisten_empty), color = MutedText, fontSize = Dimens.TextMd)
                    } else {
                        state.asistenOptions.forEach { u ->
                            val checked = u.id in selectedAsistenIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedAsistenIds = if (checked) selectedAsistenIds - u.id else selectedAsistenIds + u.id
                                    }
                                    .padding(vertical = Dimens.SpaceXs),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { c ->
                                        selectedAsistenIds = if (c) selectedAsistenIds + u.id else selectedAsistenIds - u.id
                                    }
                                )
                                Text(stringResource(R.string.asisten_item_fmt, u.nama, u.username), fontSize = Dimens.TextMd, color = PurpleInk)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAsistenDialog = false },
                    shape = RoundedCornerShape(Dimens.RadiusPill),
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                ) { Text(stringResource(R.string.action_done)) }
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
    val dashEmpty = stringResource(R.string.dash_empty)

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
                .padding(horizontal = Dimens.Space18)
                .verticalScroll(rememberScrollState())
        ) {
            FigmaScreenHeader(
                title = stringResource(R.string.title_detail_jadwal),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
            ErrorBanner(state.errorMessage)
            if (state.isLoading) {
                LoadingBox()
            } else {
                state.selectedJadwal?.let { j ->
                    val rows = buildList {
                        add(stringResource(R.string.col_hari) to j.hari)
                        add(stringResource(R.string.col_nama) to j.matakuliah)
                        add(
                            stringResource(R.string.label_jam_masuk_cap) to stringResource(
                                R.string.time_wib_fmt,
                                j.jamMasuk.take(AppConstants.Bounds.TIME_HH_MM_LEN)
                            )
                        )
                        add(
                            stringResource(R.string.label_jam_keluar_cap) to stringResource(
                                R.string.time_wib_fmt,
                                j.jamKeluar.take(AppConstants.Bounds.TIME_HH_MM_LEN)
                            )
                        )
                        add(stringResource(R.string.col_ruangan) to j.ruangan)
                        if (!j.kelas.isNullOrBlank()) add(stringResource(R.string.col_kelas) to j.kelas)
                        add(stringResource(R.string.label_nama_instruktur) to (j.namaInstruktur ?: dashEmpty))
                        add(stringResource(R.string.label_nama_asisten) to j.namaAsisten.ifBlank { dashEmpty })
                        add(stringResource(R.string.label_deskripsi) to ValidationHelpers.extractDeskripsi(j.dynamicFields))
                    }
                    FigmaDetailCard(rows = rows)
                    Spacer(Modifier.height(Dimens.Space24))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        FigmaPrimaryPillButton(
                            text = stringResource(R.string.action_change),
                            onClick = { onNavigateEdit(j.id) }
                        )
                    }
                }
            }
        }
    }
}
