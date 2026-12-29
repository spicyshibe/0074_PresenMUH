package com.example.presenmuh.ui.view.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.ValidationHelpers
import com.example.presenmuh.ui.components.*
import com.example.presenmuh.ui.theme.*
import com.example.presenmuh.ui.viewmodel.DashboardViewModel

@Composable
fun AdminDashboardScreen(
    dashboardViewModel: DashboardViewModel,
    onSelectBottomTab: (AdminNavTab) -> Unit,
    onConfirmLogout: () -> Unit
) {
    val state by dashboardViewModel.adminState.collectAsState()
    val scrollState = rememberScrollState()

    var instrukturDigits by remember { mutableStateOf("") }
    var asistenDigits by remember { mutableStateOf("") }
    var confirmTarifStatus by remember { mutableStateOf<String?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        dashboardViewModel.loadAdminDashboard()
    }

    LaunchedEffect(state.tarifInstruktur, state.tarifAsisten) {
        instrukturDigits = ValidationHelpers.sanitizeTarifDigits(state.tarifInstruktur.toString())
        asistenDigits = ValidationHelpers.sanitizeTarifDigits(state.tarifAsisten.toString())
    }

    LaunchedEffect(state.errorMessage, state.successMessage) {
        if (state.errorMessage != null || state.successMessage != null) {
            scrollState.animateScrollTo(0)
        }
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AdminBottomNav(selectedTab = AdminNavTab.DASHBOARD, onSelect = onSelectBottomTab) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .formImeScroll(innerPadding, scrollState)
                .padding(horizontal = Dimens.SpaceLg)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Dimens.SpaceMd),
                horizontalArrangement = Arrangement.End
            ) {
                FigmaLogoutPillButton(onClick = { showLogoutDialog = true })
            }

            FigmaScreenHeader(title = stringResource(R.string.title_admin_attendance_monitor))

            ErrorBanner(state.errorMessage)
            SuccessBanner(state.successMessage)
            if (state.successMessage != null) {
                Spacer(Modifier.height(Dimens.Space10))
            }

            if (state.isLoading && state.attendanceSummary.isEmpty()) {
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
                            Text(stringResource(R.string.col_nama), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextSm, modifier = Modifier.weight(0.28f))
                            Text(stringResource(R.string.col_mk_short), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextSm, modifier = Modifier.weight(0.32f))
                            Text(stringResource(R.string.col_kelas), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextSm, modifier = Modifier.weight(0.18f))
                            Text(stringResource(R.string.col_total_kehadiran), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextSm, modifier = Modifier.weight(0.22f))
                        }
                        HorizontalDivider(color = SubtleDivider)
                        if (state.attendanceSummary.isEmpty()) {
                            EmptyStateView(stringResource(R.string.admin_summary_empty))
                        } else {
                            state.attendanceSummary.forEachIndexed { idx, row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = Dimens.Space10, horizontal = Dimens.Space10),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(row.nama, fontSize = Dimens.TextSm, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.28f))
                                    Text(row.matakuliah, fontSize = Dimens.TextSm, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.32f))
                                    Text(row.kelas, fontSize = Dimens.TextSm, color = MutedText, modifier = Modifier.weight(0.18f))
                                    Text("${row.totalKehadiran}", fontSize = Dimens.TextSm, fontWeight = FontWeight.SemiBold, color = PurpleInk, modifier = Modifier.weight(0.22f))
                                }
                                if (idx < state.attendanceSummary.lastIndex) {
                                    HorizontalDivider(color = SubtleDivider)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(Dimens.Space24))
            Text(
                text = stringResource(R.string.section_penentuan_gaji),
                fontSize = Dimens.TextSection,
                fontWeight = FontWeight.Bold,
                color = PurpleInk,
                modifier = Modifier.padding(bottom = Dimens.Space14)
            )

            TarifInputRow(
                label = stringResource(R.string.label_instruktur),
                digits = instrukturDigits,
                onDigitsChange = {
                    instrukturDigits = ValidationHelpers.sanitizeTarifDigits(it)
                    dashboardViewModel.clearMessages()
                },
                onSaveClick = { confirmTarifStatus = AppConstants.TeacherStatus.INSTRUKTUR }
            )
            Spacer(Modifier.height(Dimens.Space12))
            TarifInputRow(
                label = stringResource(R.string.label_asisten),
                digits = asistenDigits,
                onDigitsChange = {
                    asistenDigits = ValidationHelpers.sanitizeTarifDigits(it)
                    dashboardViewModel.clearMessages()
                },
                onSaveClick = { confirmTarifStatus = AppConstants.TeacherStatus.ASISTEN }
            )

            Spacer(Modifier.height(Dimens.Space28))
        }
    }

    confirmTarifStatus?.let { status ->
        val isInstruktur = status == AppConstants.TeacherStatus.INSTRUKTUR
        val label = stringResource(if (isInstruktur) R.string.label_tarif_instruktur else R.string.label_tarif_asisten)
        val rawDigits = if (isInstruktur) instrukturDigits else asistenDigits
        FigmaConfirmDialog(
            title = stringResource(R.string.confirm_title),
            message = stringResource(R.string.dialog_save_tarif_msg_fmt, label),
            confirmText = stringResource(R.string.action_save),
            onConfirm = {
                confirmTarifStatus = null
                dashboardViewModel.updateTarif(status, rawDigits)
            },
            onDismiss = { confirmTarifStatus = null }
        )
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
private fun TarifInputRow(
    label: String,
    digits: String,
    onDigitsChange: (String) -> Unit,
    onSaveClick: () -> Unit
) {
    val currencyTransformation = remember { CurrencyVisualTransformation() }
    val zeroPlaceholder = remember {
        ValidationHelpers.formatTarifWithDecimal(AppConstants.Format.DIGIT_ZERO_CHAR.toString())
    }
    var isFocused by remember { mutableStateOf(false) }
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)

    LaunchedEffect(isFocused, imeBottom) {
        if (isFocused && imeBottom > 0) {
            bringIntoViewRequester.bringIntoView()
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(bringIntoViewRequester),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space12)
    ) {
        Text(
            text = label,
            fontSize = Dimens.TextBase,
            fontWeight = FontWeight.Medium,
            color = PurpleInk,
            modifier = Modifier.width(Dimens.SizeTarifLabelWidth)
        )
        OutlinedTextField(
            value = digits,
            onValueChange = onDigitsChange,
            placeholder = { Text(zeroPlaceholder, fontSize = Dimens.TextMd, color = MutedText) },
            singleLine = true,
            visualTransformation = currencyTransformation,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(Dimens.RadiusField),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PurplePrimary,
                unfocusedBorderColor = LavenderBorder
            ),
            modifier = Modifier
                .weight(1f)
                .onFocusChanged { isFocused = it.isFocused }
        )
        Surface(
            onClick = onSaveClick,
            color = PurplePrimary,
            shape = RoundedCornerShape(Dimens.RadiusMd),
            modifier = Modifier.size(Dimens.SizeBtnHeight)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = stringResource(R.string.cd_save_tarif_fmt, label),
                    tint = WhiteBg
                )
            }
        }
    }
}
