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
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.ContentUriHelper
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.ui.common.UiText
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
    var csvLocalError by remember { mutableStateOf<UiText?>(null) }

    val csvPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            ContentUriHelper.readUriBytes(
                context,
                uri,
                AppConstants.Export.CSV_DEFAULT_PENGGUNA,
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
                    .padding(horizontal = Dimens.SpaceLg)
                    .verticalScroll(rememberScrollState())
            ) {
                FigmaScreenHeader(title = stringResource(R.string.title_manage_pengguna))
                CompactSearchField(
                    query = state.searchQuery,
                    onQueryChange = { viewModel.updateSearch(it) },
                    placeholder = stringResource(R.string.pengguna_search_hint)
                )
                Spacer(Modifier.height(Dimens.Space12))
                ErrorBanner(csvLocalError ?: state.errorMessage)
                SuccessBanner(state.successMessage)
                if (state.successMessage != null) {
                    Spacer(Modifier.height(Dimens.SpaceMd))
                }

                if (state.isLoading && state.users.isEmpty()) {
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
                                Text(stringResource(R.string.col_nama), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextSm, modifier = Modifier.weight(0.34f))
                                Text(stringResource(R.string.col_status), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextSm, modifier = Modifier.weight(0.24f))
                                Text(stringResource(R.string.col_action), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextSm, modifier = Modifier.weight(0.42f))
                            }
                            HorizontalDivider(color = SubtleDivider)
                            if (state.users.isEmpty()) {
                                EmptyStateView(stringResource(R.string.pengguna_empty))
                            } else {
                                state.users.forEachIndexed { idx, user ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = Dimens.SpaceMd, horizontal = Dimens.Space10),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(user.nama, fontSize = Dimens.TextSm, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.34f))
                                        Text(user.status ?: AppConstants.TeacherStatus.ASISTEN, fontSize = Dimens.TextXs, color = PurpleHeaderInk, fontWeight = FontWeight.Medium, modifier = Modifier.weight(0.24f))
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
                    Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.cd_add_pengguna))
                }
            }
        }
    }

    deleteUserId?.let { uid ->
        FigmaConfirmDialog(
            title = stringResource(R.string.dialog_delete_title),
            message = stringResource(R.string.dialog_delete_pengguna_msg),
            confirmText = stringResource(R.string.action_hapus),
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
            fieldLabel = stringResource(R.string.csv_field_pengguna),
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
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val statusOptions = stringArrayResource(R.array.teacher_status_options)

    var nama by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(AppConstants.TeacherStatus.ASISTEN) }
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
            status = u.status ?: AppConstants.TeacherStatus.ASISTEN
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
                .padding(horizontal = Dimens.Space18)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12)
        ) {
            FigmaScreenHeader(
                title = stringResource(R.string.title_form_pengguna),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )

            ErrorBanner(state.errorMessage)

            FigmaLabeledField(
                label = stringResource(R.string.label_name),
                value = nama,
                onValueChange = { nama = it },
                placeholder = stringResource(R.string.hint_name)
            )

            Column {
                Text(
                    stringResource(R.string.label_status),
                    fontSize = Dimens.TextMd,
                    fontWeight = FontWeight.SemiBold,
                    color = PurpleInk,
                    modifier = Modifier.padding(bottom = Dimens.SpaceSm)
                )
                ExposedDropdownMenuBox(
                    expanded = showStatusMenu,
                    onExpandedChange = { showStatusMenu = !showStatusMenu }
                ) {
                    OutlinedTextField(
                        value = status,
                        onValueChange = {},
                        readOnly = true,
                        placeholder = { Text(stringResource(R.string.hint_select_status), fontSize = Dimens.TextMd, color = MutedText) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showStatusMenu) },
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
                        expanded = showStatusMenu,
                        onDismissRequest = { showStatusMenu = false },
                        containerColor = WhiteBg
                    ) {
                        statusOptions.forEach { st ->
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
                .joinToString(", ") {
                    context.getString(R.string.jadwal_summary_item_fmt, it.matakuliah, it.hari)
                }
            FigmaLabeledField(
                label = stringResource(R.string.label_jadwal),
                value = jadwalSummary,
                onValueChange = {},
                placeholder = stringResource(R.string.hint_select_jadwal),
                readOnly = true,
                trailingIcon = { Icon(Icons.Filled.ExpandMore, contentDescription = null, tint = MutedText) },
                onClickReadOnly = { showJadwalPickerDialog = true }
            )

            Surface(
                shape = RoundedCornerShape(Dimens.RadiusMd),
                color = LavenderLight,
                border = BorderStroke(Dimens.StrokeHairline, LavenderBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(Dimens.Space12)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { showCredOptions = !showCredOptions },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(if (userId == 0) R.string.cred_toggle_create else R.string.cred_toggle_edit),
                            fontSize = Dimens.TextMd,
                            fontWeight = FontWeight.SemiBold,
                            color = PurpleHeaderInk
                        )
                        Icon(if (showCredOptions) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = PurpleHeaderInk)
                    }
                    if (showCredOptions) {
                        Spacer(Modifier.height(Dimens.SpaceMd))
                        FigmaLabeledField(
                            label = stringResource(R.string.label_username_optional),
                            value = customUsername,
                            onValueChange = { customUsername = it },
                            placeholder = stringResource(R.string.hint_username_auto)
                        )
                        Spacer(Modifier.height(Dimens.SpaceMd))
                        FigmaLabeledField(
                            label = stringResource(R.string.label_password_optional),
                            value = customPassword,
                            onValueChange = { customPassword = it },
                            placeholder = stringResource(R.string.hint_password_default),
                            isPassword = true
                        )
                    }
                }
            }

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
            message = stringResource(R.string.dialog_save_pengguna_msg),
            confirmText = stringResource(R.string.action_save),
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
            shape = RoundedCornerShape(Dimens.RadiusDialog),
            title = {
                Text(stringResource(R.string.dialog_pick_jadwal_title), fontWeight = FontWeight.Bold, color = PurpleInk)
            },
            text = {
                Column(modifier = Modifier.heightIn(max = Dimens.DialogMaxHeightLg).verticalScroll(rememberScrollState())) {
                    if (state.scheduleOptions.isEmpty()) {
                        Text(stringResource(R.string.dialog_pick_jadwal_empty), color = MutedText, fontSize = Dimens.TextMd)
                    } else {
                        state.scheduleOptions.forEach { j ->
                            val checked = j.id in selectedJadwalIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedJadwalIds = if (checked) selectedJadwalIds - j.id else selectedJadwalIds + j.id
                                    }
                                    .padding(vertical = Dimens.SpaceSm),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { isChecked ->
                                        selectedJadwalIds = if (isChecked) selectedJadwalIds + j.id else selectedJadwalIds - j.id
                                    }
                                )
                                Column {
                                    Text(
                                        text = if (j.kelas != null) {
                                            stringResource(R.string.jadwal_title_optional_kelas_fmt, j.matakuliah, j.kelas)
                                        } else {
                                            j.matakuliah
                                        },
                                        fontWeight = FontWeight.Medium,
                                        fontSize = Dimens.TextMd,
                                        color = PurpleInk
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.jadwal_item_meta_fmt,
                                            j.hari,
                                            j.jamMasuk.take(AppConstants.Bounds.TIME_HH_MM_LEN),
                                            j.jamKeluar.take(AppConstants.Bounds.TIME_HH_MM_LEN),
                                            j.ruangan
                                        ),
                                        fontSize = Dimens.TextXs,
                                        color = MutedText
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showJadwalPickerDialog = false },
                    shape = RoundedCornerShape(Dimens.RadiusPill),
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                ) { Text(stringResource(R.string.action_done)) }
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
    val dashEmpty = stringResource(R.string.dash_empty)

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
                .padding(horizontal = Dimens.Space18)
                .verticalScroll(rememberScrollState())
        ) {
            FigmaScreenHeader(
                title = stringResource(R.string.title_detail_pengguna),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
            ErrorBanner(state.errorMessage)
            if (state.isLoading) {
                LoadingBox()
            } else {
                state.selectedUser?.let { u ->
                    val jadwalText = if (u.jadwalList.isEmpty()) dashEmpty else u.jadwalList.joinToString("\n") { it.label }
                    val rows = listOf(
                        stringResource(R.string.label_name) to u.nama,
                        stringResource(R.string.label_username) to u.username,
                        stringResource(R.string.label_status) to (u.status ?: u.role),
                        stringResource(R.string.label_telegram) to (u.telegramId ?: dashEmpty),
                        stringResource(R.string.label_jadwal) to jadwalText
                    ) + (u.dynamicFields?.entries?.map { it.key to it.value } ?: emptyList())
                    FigmaDetailCard(rows = rows)
                    Spacer(Modifier.height(Dimens.Space24))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        FigmaPrimaryPillButton(
                            text = stringResource(R.string.action_change),
                            onClick = { onNavigateEdit(u.id) }
                        )
                    }
                }
            }
        }
    }
}
