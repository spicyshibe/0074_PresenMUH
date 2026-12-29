package com.example.presenmuh.ui.view.rekap

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.PeriodDefaults
import com.example.presenmuh.ui.components.*
import com.example.presenmuh.ui.theme.*
import com.example.presenmuh.ui.viewmodel.PresensiViewModel
import com.example.presenmuh.ui.viewmodel.RekapViewModel
import java.util.Calendar

private enum class MonthPickerTarget { AWAL, AKHIR }

@Composable
fun AdminPresensiScreen(
    presensiViewModel: PresensiViewModel,
    onSelectBottomTab: (AdminNavTab) -> Unit,
    onNavigateCetakGaji: () -> Unit
) {
    val state by presensiViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        presensiViewModel.loadPresensi()
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AdminBottomNav(selectedTab = AdminNavTab.PRESENSI, onSelect = onSelectBottomTab) }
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
                FigmaScreenHeader(title = stringResource(R.string.title_admin_presensi))
                CompactSearchField(
                    query = state.searchQuery,
                    onQueryChange = { presensiViewModel.updateSearch(it) },
                    placeholder = stringResource(R.string.admin_presensi_search_hint)
                )
                Spacer(Modifier.height(Dimens.Space12))
                ErrorBanner(state.errorMessage)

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
                                Text(stringResource(R.string.col_mk_short), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextSm, modifier = Modifier.weight(0.40f))
                                Text(stringResource(R.string.col_nama), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextSm, modifier = Modifier.weight(0.32f))
                            }
                            HorizontalDivider(color = SubtleDivider)
                            if (state.list.isEmpty()) {
                                EmptyStateView(stringResource(R.string.admin_presensi_empty))
                            } else {
                                state.list.forEachIndexed { idx, p ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = Dimens.Space10, horizontal = Dimens.Space10),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(p.tanggal.take(AppConstants.Bounds.ISO_DATE_LEN), fontSize = Dimens.TextXs, color = PurpleInk, modifier = Modifier.weight(0.28f))
                                        Text(p.matakuliah, fontSize = Dimens.TextXs, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.40f))
                                        Text(p.nama, fontSize = Dimens.TextXs, color = MutedText, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.32f))
                                    }
                                    if (idx < state.list.lastIndex) {
                                        HorizontalDivider(color = SubtleDivider)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(Dimens.SpaceCtaBottom))
            }

            FigmaPrimaryPillButton(
                text = stringResource(R.string.btn_cetak_gaji),
                onClick = onNavigateCetakGaji,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.SpaceXl, vertical = Dimens.SpaceLg)
            )
        }
    }
}

@Composable
fun RekapPerolehanGajiScreen(
    rekapViewModel: RekapViewModel,
    onSelectBottomTab: (AdminNavTab) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val state by rekapViewModel.uiState.collectAsState()

    var pickerTarget by remember { mutableStateOf<MonthPickerTarget?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showArsipDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        rekapViewModel.loadRekap()
        rekapViewModel.loadArsip()
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AdminBottomNav(selectedTab = AdminNavTab.PRESENSI, onSelect = onSelectBottomTab) }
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
                FigmaScreenHeader(
                    title = stringResource(R.string.title_cetak_gaji),
                    canNavigateBack = true,
                    onNavigateBack = onNavigateBack,
                    trailing = {
                        IconButton(onClick = {
                            rekapViewModel.loadArsip()
                            showArsipDialog = true
                        }) {
                            Icon(
                                Icons.Filled.History,
                                contentDescription = stringResource(R.string.cd_arsip_cetak),
                                tint = PurplePrimary
                            )
                        }
                    }
                )

                // Month range filter: Bulan : [YYYY-MM] - [YYYY-MM] (unlimited year stepper)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
                ) {
                    Text(stringResource(R.string.label_bulan_colon), fontSize = Dimens.TextMd, fontWeight = FontWeight.SemiBold, color = PurpleInk)
                    MonthPickerField(
                        value = state.bulanAwal,
                        onClick = { pickerTarget = MonthPickerTarget.AWAL },
                        modifier = Modifier.weight(1f)
                    )
                    Text(stringResource(R.string.range_dash), fontSize = Dimens.TextSubtitle, fontWeight = FontWeight.Bold, color = PurpleInk)
                    MonthPickerField(
                        value = state.bulanAkhir,
                        onClick = { pickerTarget = MonthPickerTarget.AKHIR },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(Dimens.Space10))
                CompactSearchField(
                    query = state.searchQuery,
                    onQueryChange = { rekapViewModel.updateSearch(it) },
                    placeholder = stringResource(R.string.rekap_search_hint)
                )
                Spacer(Modifier.height(Dimens.Space10))
                ErrorBanner(state.errorMessage)
                SuccessBanner(state.successMessage)
                if (state.successMessage != null) {
                    Spacer(Modifier.height(Dimens.SpaceMd))
                }

                // 8-column table: Tanggal | Nama | MK | Semester | Tahun Ajaran | Status | Kehadiran | Gaji
                Surface(
                    shape = RoundedCornerShape(Dimens.RadiusCard),
                    border = BorderStroke(Dimens.StrokeHairline, LavenderBorder),
                    color = WhiteBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        Row(
                            modifier = Modifier
                                .width(Dimens.TableRekapWidth)
                                .background(LavenderSurface)
                                .padding(vertical = Dimens.Space10, horizontal = Dimens.Space10)
                        ) {
                            Text(stringResource(R.string.col_tanggal), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.width(Dimens.ColRekapTanggal))
                            Text(stringResource(R.string.col_nama), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.width(Dimens.ColRekapNama))
                            Text(stringResource(R.string.col_mk_short), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.width(Dimens.ColRekapMk))
                            Text(stringResource(R.string.col_semester), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.width(Dimens.ColRekapSemester))
                            Text(stringResource(R.string.col_tahun_ajaran), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.width(Dimens.ColRekapTa))
                            Text(stringResource(R.string.col_status), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.width(Dimens.ColRekapStatus))
                            Text(stringResource(R.string.col_kehadiran), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.width(Dimens.ColRekapKehadiran))
                            Text(stringResource(R.string.col_gaji), fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = Dimens.TextXs, modifier = Modifier.width(Dimens.ColRekapGaji))
                        }
                        HorizontalDivider(color = SubtleDivider, modifier = Modifier.width(Dimens.TableRekapWidth))
                        if (state.isLoading && state.rows.isEmpty()) {
                            Box(modifier = Modifier.width(Dimens.WidthEmptyTable)) { LoadingBox() }
                        } else if (state.rows.isEmpty()) {
                            Box(modifier = Modifier.width(Dimens.WidthEmptyTable)) {
                                EmptyStateView(stringResource(R.string.rekap_empty))
                            }
                        } else {
                            state.rows.forEachIndexed { idx, r ->
                                Row(
                                    modifier = Modifier
                                        .width(Dimens.TableRekapWidth)
                                        .padding(vertical = Dimens.Space10, horizontal = Dimens.Space10),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(r.tanggal.take(AppConstants.Bounds.ISO_DATE_LEN), fontSize = Dimens.TextXs, color = MutedText, modifier = Modifier.width(Dimens.ColRekapTanggal))
                                    Text(r.nama, fontSize = Dimens.TextXs, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(Dimens.ColRekapNama))
                                    Text(r.matakuliah, fontSize = Dimens.TextXs, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(Dimens.ColRekapMk))
                                    Text("${r.semester}", fontSize = Dimens.TextXs, color = MutedText, modifier = Modifier.width(Dimens.ColRekapSemester))
                                    Text(r.tahunAjaran, fontSize = Dimens.TextXs, color = MutedText, modifier = Modifier.width(Dimens.ColRekapTa))
                                    Text(r.statusPengajar, fontSize = Dimens.TextXs, color = PurpleHeaderInk, fontWeight = FontWeight.Medium, modifier = Modifier.width(Dimens.ColRekapStatus))
                                    Text("${r.totalKehadiran}", fontSize = Dimens.TextXs, fontWeight = FontWeight.SemiBold, color = PurpleInk, modifier = Modifier.width(Dimens.ColRekapKehadiran))
                                    Text(rekapViewModel.formatRupiah(r.totalGaji), fontSize = Dimens.TextXs, fontWeight = FontWeight.Bold, color = PurplePrimary, modifier = Modifier.width(Dimens.ColRekapGaji))
                                }
                                if (idx < state.rows.lastIndex) {
                                    HorizontalDivider(color = SubtleDivider, modifier = Modifier.width(Dimens.TableRekapWidth))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(Dimens.Space12))
                Surface(
                    color = LavenderLight,
                    shape = RoundedCornerShape(Dimens.RadiusMd),
                    border = BorderStroke(Dimens.StrokeHairline, LavenderBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = Dimens.Space14, vertical = Dimens.Space12),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.label_total_pembayaran), fontSize = Dimens.TextMd, fontWeight = FontWeight.Bold, color = PurpleInk)
                        Text(rekapViewModel.formatRupiah(state.grandTotal), fontSize = Dimens.TextLg, fontWeight = FontWeight.Bold, color = PurplePrimary)
                    }
                }
                Spacer(Modifier.height(Dimens.SpaceCtaBottom))
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(Dimens.SpaceLg)
            ) {
                FigmaPrimaryPillButton(
                    text = stringResource(R.string.btn_cetak),
                    isLoading = state.isLoading,
                    onClick = { showExportDialog = true }
                )
            }
        }
    }

    if (showExportDialog) {
        ExportFormatDialog(
            title = stringResource(R.string.dialog_export_payroll_title),
            onExportPdf = {
                rekapViewModel.cetakAndExport(asPdf = true) { file ->
                    rekapViewModel.buildOpenIntent(file).onSuccess { intent ->
                        runCatching { context.startActivity(intent) }
                    }
                }
            },
            onExportCsv = {
                rekapViewModel.cetakAndExport(asPdf = false) { file ->
                    rekapViewModel.buildOpenIntent(file).onSuccess { intent ->
                        runCatching { context.startActivity(intent) }
                    }
                }
            },
            onDismiss = { showExportDialog = false }
        )
    }

    if (showArsipDialog) {
        AlertDialog(
            onDismissRequest = { showArsipDialog = false },
            containerColor = WhiteBg,
            shape = RoundedCornerShape(Dimens.RadiusDialog),
            title = {
                Text(stringResource(R.string.dialog_arsip_title), fontWeight = FontWeight.Bold, color = PurpleInk)
            },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = Dimens.DialogMaxHeightXl).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
                ) {
                    if (state.arsipList.isEmpty()) {
                        Text(stringResource(R.string.dialog_arsip_empty), fontSize = Dimens.TextMd, color = MutedText)
                    } else {
                        state.arsipList.forEach { a ->
                            Surface(color = LavenderLight, shape = RoundedCornerShape(Dimens.RadiusField), border = BorderStroke(Dimens.StrokeHairline, LavenderBorder)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(Dimens.Space10),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            stringResource(R.string.arsip_header_fmt, a.nama, a.matakuliah),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = Dimens.TextSm,
                                            color = PurpleInk
                                        )
                                        Text(
                                            stringResource(
                                                R.string.arsip_subtitle_fmt,
                                                a.bulanAwal,
                                                a.bulanAkhir,
                                                a.totalKehadiran,
                                                rekapViewModel.formatRupiah(a.totalGaji)
                                            ),
                                            fontSize = Dimens.TextXs,
                                            color = MutedText
                                        )
                                    }
                                    IconButton(onClick = { rekapViewModel.deleteArsip(a.id) }) {
                                        Icon(
                                            Icons.Filled.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_delete_arsip),
                                            tint = DangerRed,
                                            modifier = Modifier.size(Dimens.IconMd)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showArsipDialog = false },
                    shape = RoundedCornerShape(Dimens.RadiusPill),
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                ) { Text(stringResource(R.string.action_close)) }
            }
        )
    }

    pickerTarget?.let { target ->
        val isStart = target == MonthPickerTarget.AWAL
        MonthYearPickerDialog(
            title = stringResource(if (isStart) R.string.dialog_picker_start_title else R.string.dialog_picker_end_title),
            initialYm = if (isStart) state.bulanAwal else state.bulanAkhir,
            minYm = if (isStart) null else state.bulanAwal,
            onSelect = { chosen ->
                pickerTarget = null
                if (isStart) {
                    val nextAkhir = if (state.bulanAkhir < chosen) chosen else state.bulanAkhir
                    rekapViewModel.setMonthRange(chosen, nextAkhir)
                } else {
                    rekapViewModel.setMonthRange(state.bulanAwal, chosen)
                }
            },
            onResetDefault = {
                pickerTarget = null
                rekapViewModel.resetDefaultRange()
            },
            onDismiss = { pickerTarget = null }
        )
    }
}

@Composable
private fun MonthPickerField(
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            trailingIcon = {
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = stringResource(R.string.cd_select_month),
                    tint = PurplePrimary
                )
            },
            shape = RoundedCornerShape(Dimens.RadiusField),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PurplePrimary,
                unfocusedBorderColor = LavenderBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(Dimens.RadiusField))
                .clickable(onClick = onClick)
        )
    }
}

@Composable
private fun MonthYearPickerDialog(
    title: String,
    initialYm: String,
    minYm: String?,
    onSelect: (String) -> Unit,
    onResetDefault: () -> Unit,
    onDismiss: () -> Unit
) {
    val fallbackYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    var displayYear by remember(initialYm) {
        mutableStateOf(PeriodDefaults.parseYearMonth(initialYm)?.first ?: fallbackYear)
    }
    val monthNames = stringArrayResource(R.array.month_short_names).toList()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WhiteBg,
        shape = RoundedCornerShape(Dimens.RadiusDialog),
        title = { Text(title, fontWeight = FontWeight.Bold, color = PurpleInk) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space12)) {
                Surface(
                    shape = RoundedCornerShape(Dimens.RadiusMd),
                    color = LavenderLight,
                    border = BorderStroke(Dimens.StrokeHairline, LavenderBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimens.SpaceMd, vertical = Dimens.SpaceXs),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { if (displayYear > AppConstants.Bounds.PICKER_MIN_YEAR) displayYear -= 1 }) {
                            Icon(Icons.Filled.ChevronLeft, contentDescription = stringResource(R.string.cd_prev_year), tint = PurplePrimary)
                        }
                        Text(
                            text = displayYear.toString(),
                            fontSize = Dimens.TextPickerYear,
                            fontWeight = FontWeight.Bold,
                            color = PurpleInk
                        )
                        IconButton(onClick = { if (displayYear < AppConstants.Bounds.PICKER_MAX_YEAR) displayYear += 1 }) {
                            Icon(Icons.Filled.ChevronRight, contentDescription = stringResource(R.string.cd_next_year), tint = PurplePrimary)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)) {
                    monthNames.chunked(AppConstants.Bounds.MONTH_GRID_COLUMNS).forEachIndexed { rowIdx, monthLabels ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
                        ) {
                            monthLabels.forEachIndexed { colIdx, label ->
                                val monthNum = rowIdx * AppConstants.Bounds.MONTH_GRID_COLUMNS + colIdx + 1
                                val candidateYm = PeriodDefaults.formatYearMonth(displayYear, monthNum)
                                val isSelected = candidateYm == initialYm
                                val isEnabled = minYm == null || candidateYm >= minYm
                                Surface(
                                    onClick = { if (isEnabled) onSelect(candidateYm) },
                                    enabled = isEnabled,
                                    shape = RoundedCornerShape(Dimens.RadiusField),
                                    color = when {
                                        isSelected -> PurplePrimary
                                        isEnabled -> LavenderSurface
                                        else -> WhiteBg
                                    },
                                    border = BorderStroke(Dimens.StrokeHairline, if (isSelected) PurplePrimary else LavenderBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = label,
                                        textAlign = TextAlign.Center,
                                        fontSize = Dimens.TextMd,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = when {
                                            isSelected -> WhiteBg
                                            isEnabled -> PurpleInk
                                            else -> MutedText.copy(alpha = 0.4f)
                                        },
                                        modifier = Modifier.padding(vertical = Dimens.Space10)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onResetDefault) {
                Text(stringResource(R.string.action_reset_default_period), color = PurplePrimary, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(Dimens.RadiusPill),
                border = BorderStroke(Dimens.StrokeHairline, LavenderBorder)
            ) { Text(stringResource(R.string.action_cancel), color = PurplePrimary) }
        }
    )
}
