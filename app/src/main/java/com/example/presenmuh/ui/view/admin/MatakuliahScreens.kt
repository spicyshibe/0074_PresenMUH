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
                .padding(horizontal = Dimens.Space18)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12)
        ) {
            FigmaScreenHeader(
                title = stringResource(R.string.title_form_matakuliah),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )

            ErrorBanner(state.errorMessage)

            FigmaLabeledField(
                label = stringResource(R.string.col_matakuliah),
                value = nama,
                onValueChange = { nama = it },
                placeholder = stringResource(R.string.hint_nama_matakuliah)
            )
            FigmaLabeledField(
                label = stringResource(R.string.col_smt),
                value = smt,
                onValueChange = { smt = it },
                placeholder = stringResource(
                    R.string.hint_smt_fmt,
                    AppConstants.Bounds.MIN_SEMESTER,
                    AppConstants.Bounds.MAX_SEMESTER
                ),
                keyboardType = KeyboardType.Number
            )
            FigmaLabeledField(
                label = stringResource(R.string.label_tahun_ajaran),
                value = tahunAjaran,
                onValueChange = { tahunAjaran = it },
                placeholder = stringResource(R.string.example_prefix_fmt, suggestedAcademicYear)
            )
            FigmaLabeledField(
                label = stringResource(R.string.col_sks),
                value = sks,
                onValueChange = { sks = it },
                placeholder = stringResource(
                    R.string.hint_sks_fmt,
                    AppConstants.Bounds.MIN_SKS,
                    AppConstants.Bounds.MAX_SKS
                ),
                keyboardType = KeyboardType.Number
            )

            CollapsibleDynamicFieldsSection(
                fields = dynamicFields,
                onFieldsChange = { dynamicFields = it }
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
                        stringResource(R.string.col_sks) to m.sks.toString()
                    ) + (m.dynamicFields?.entries?.map { it.key to it.value } ?: emptyList())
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
