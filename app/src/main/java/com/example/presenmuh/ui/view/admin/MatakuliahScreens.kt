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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.ContentUriHelper
import com.example.presenmuh.data.local.PeriodDefaults
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.data.local.ValidationHelpers
import com.example.presenmuh.ui.common.UiText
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
    var csvLocalError by remember { mutableStateOf<UiText?>(null) }

    val csvPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            ContentUriHelper.readUriBytes(
                context,
                uri,
                AppConstants.Export.CSV_DEFAULT_MATKUL,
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
                    .padding(horizontal = Dimens.SpaceLg)
                    .verticalScroll(rememberScrollState())
            ) {
                FigmaScreenHeader(title = stringResource(R.string.title_manage_matakuliah))
                CompactSearchField(
                    query = state.searchQuery,
                    onQueryChange = { viewModel.updateSearch(it) },
                    placeholder = stringResource(R.string.matakuliah_search_hint)
                )
                Spacer(Modifier.height(Dimens.Space12))
                ErrorBanner(csvLocalError ?: state.errorMessage)
                SuccessBanner(state.successMessage)
                if (state.successMessage != null) {
                    Spacer(Modifier.height(Dimens.SpaceMd))
                }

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
                                Text(stringResource(R.string.col_matakuliah), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextSm, modifier = Modifier.weight(0.36f))
                                Text(stringResource(R.string.col_smt), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextSm, modifier = Modifier.weight(0.11f))
                                Text(stringResource(R.string.col_sks), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextSm, modifier = Modifier.weight(0.11f))
                                Text(stringResource(R.string.col_action), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextSm, modifier = Modifier.weight(0.42f))
                            }
                            HorizontalDivider(color = SubtleDivider)
                            if (state.list.isEmpty()) {
                                EmptyStateView(stringResource(R.string.matakuliah_empty))
                            } else {
                                state.list.forEachIndexed { idx, mk ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = Dimens.SpaceMd, horizontal = Dimens.Space10),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(mk.namaMatakuliah, fontSize = Dimens.TextSm, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.36f))
                                        Text("${mk.semester}", fontSize = Dimens.TextSm, color = MutedText, modifier = Modifier.weight(0.11f))
                                        Text("${mk.sks}", fontSize = Dimens.TextSm, color = MutedText, modifier = Modifier.weight(0.11f))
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
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_add_matakuliah))
                }
            }
        }
    }

    deleteId?.let { id ->
        FigmaConfirmDialog(
            title = stringResource(R.string.dialog_delete_title),
            message = stringResource(R.string.dialog_delete_matakuliah_msg),
            confirmText = stringResource(R.string.action_hapus),
            onConfirm = {
                deleteId = null
                viewModel.deleteMatakuliah(id)
            },
            onDismiss = { deleteId = null }
        )
    }

    if (showCsvDialog) {
        FigmaCsvUploadDialog(
            fieldLabel = stringResource(R.string.csv_field_matakuliah),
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
fun MatakuliahFormScreen(
    mkId: Int,
    viewModel: MatakuliahViewModel,
    onSelectBottomTab: (AdminNavTab) -> Unit,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val suggestedAcademicYear = remember { PeriodDefaults.defaultAcademicYear() }
    val suggestedPair = remember(suggestedAcademicYear) {
        ValidationHelpers.parseAcademicYearPair(suggestedAcademicYear)
    }

    var nama by remember { mutableStateOf("") }
    var semester by remember(mkId) { mutableStateOf(AppConstants.Bounds.DEFAULT_SEMESTER) }
    var tahunAwal by remember(mkId) { mutableStateOf(if (mkId == 0) suggestedPair.first else "") }
    var tahunAkhir by remember(mkId) { mutableStateOf(if (mkId == 0) suggestedPair.second else "") }
    var sks by remember(mkId) { mutableStateOf(AppConstants.Bounds.DEFAULT_SKS) }
    var deskripsi by remember { mutableStateOf("") }
    var showConfirmSave by remember { mutableStateOf(false) }
    var initialized by remember(mkId) { mutableStateOf(false) }

    LaunchedEffect(mkId) {
        viewModel.clearMessages()
        viewModel.loadDetail(mkId)
    }

    LaunchedEffect(state.errorMessage) {
        if (state.errorMessage != null) {
            scrollState.animateScrollTo(0)
        }
    }

    LaunchedEffect(state.selected) {
        if (!initialized && mkId > 0 && state.selected != null) {
            val m = state.selected!!
            nama = m.namaMatakuliah
            semester = m.semester.coerceIn(AppConstants.Bounds.MIN_SEMESTER, AppConstants.Bounds.MAX_SEMESTER)
            val pair = ValidationHelpers.parseAcademicYearPair(m.tahunAjaran)
            tahunAwal = pair.first
            tahunAkhir = pair.second
            sks = m.sks.coerceIn(AppConstants.Bounds.MIN_SKS, AppConstants.Bounds.MAX_SKS)
            deskripsi = ValidationHelpers.extractDeskripsi(m.dynamicFields)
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
                .formImeScroll(innerPadding, scrollState)
                .padding(horizontal = Dimens.Space18),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12)
        ) {
            FigmaScreenHeader(
                title = stringResource(R.string.title_form_matakuliah),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )

            ErrorBanner(state.errorMessage)

            val namaError = if (nama.isNotBlank() && !ValidationHelpers.isLettersAndSpacesOnly(nama)) {
                stringResource(R.string.err_matakuliah_name_letters_only)
            } else null
            FigmaLabeledField(
                label = stringResource(R.string.col_matakuliah),
                value = nama,
                onValueChange = { nama = it },
                placeholder = stringResource(R.string.hint_nama_matakuliah),
                errorText = namaError
            )

            FigmaNumberStepperField(
                label = stringResource(R.string.col_smt),
                value = semester,
                minValue = AppConstants.Bounds.MIN_SEMESTER,
                maxValue = AppConstants.Bounds.MAX_SEMESTER,
                onValueChange = { semester = it }
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.label_tahun_ajaran),
                    fontSize = Dimens.TextMd,
                    fontWeight = FontWeight.SemiBold,
                    color = PurpleInk,
                    modifier = Modifier.padding(bottom = Dimens.SpaceSm)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMd),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FigmaLabeledField(
                        label = stringResource(R.string.label_tahun_awal),
                        value = tahunAwal,
                        onValueChange = { input ->
                            val clean = input.filter(Char::isDigit).take(AppConstants.Bounds.YEAR_DIGITS_LEN)
                            tahunAwal = clean
                            if (clean.length == AppConstants.Bounds.YEAR_DIGITS_LEN) {
                                clean.toIntOrNull()?.let { y ->
                                    if (y < AppConstants.Bounds.MAX_ACADEMIC_YEAR) {
                                        tahunAkhir = (y + 1).toString()
                                    }
                                }
                            }
                        },
                        placeholder = stringResource(R.string.hint_tahun_example_fmt, suggestedPair.first),
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = AppConstants.Format.ACADEMIC_YEAR_SEPARATOR,
                        fontSize = Dimens.TextSubtitle,
                        fontWeight = FontWeight.Bold,
                        color = PurpleInk,
                        modifier = Modifier.padding(top = Dimens.Space20)
                    )
                    FigmaLabeledField(
                        label = stringResource(R.string.label_tahun_akhir),
                        value = tahunAkhir,
                        onValueChange = { input ->
                            tahunAkhir = input.filter(Char::isDigit).take(AppConstants.Bounds.YEAR_DIGITS_LEN)
                        },
                        placeholder = stringResource(R.string.hint_tahun_example_fmt, suggestedPair.second),
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            FigmaNumberStepperField(
                label = stringResource(R.string.col_sks),
                value = sks,
                minValue = AppConstants.Bounds.MIN_SKS,
                maxValue = AppConstants.Bounds.MAX_SKS,
                onValueChange = { sks = it }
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
            message = stringResource(R.string.dialog_save_matakuliah_msg),
            confirmText = stringResource(R.string.action_save),
            onConfirm = {
                showConfirmSave = false
                viewModel.saveMatakuliah(
                    id = mkId,
                    nama = nama,
                    semester = semester,
                    tahunAwalStr = tahunAwal,
                    tahunAkhirStr = tahunAkhir,
                    sks = sks,
                    deskripsi = deskripsi,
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
                .padding(horizontal = Dimens.Space18)
                .verticalScroll(rememberScrollState())
        ) {
            FigmaScreenHeader(
                title = stringResource(R.string.title_detail_matakuliah),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
            ErrorBanner(state.errorMessage)
            if (state.isLoading) {
                LoadingBox()
            } else {
                state.selected?.let { m ->
                    val rows = listOf(
                        stringResource(R.string.col_matakuliah) to m.namaMatakuliah,
                        stringResource(R.string.col_smt) to m.semester.toString(),
                        stringResource(R.string.label_tahun_ajaran) to m.tahunAjaran,
                        stringResource(R.string.col_sks) to m.sks.toString(),
                        stringResource(R.string.label_deskripsi) to ValidationHelpers.extractDeskripsi(m.dynamicFields)
                    )
                    FigmaDetailCard(rows = rows)
                    Spacer(Modifier.height(Dimens.Space24))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        FigmaPrimaryPillButton(
                            text = stringResource(R.string.action_change),
                            onClick = { onNavigateEdit(m.id) }
                        )
                    }
                }
            }
        }
    }
}
