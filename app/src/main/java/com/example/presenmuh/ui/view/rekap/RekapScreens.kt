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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                FigmaScreenHeader(title = "Presensi")
                CompactSearchField(
                    query = state.searchQuery,
                    onQueryChange = { presensiViewModel.updateSearch(it) },
                    placeholder = "Cari tanggal, MK, atau nama..."
                )
                Spacer(Modifier.height(12.dp))
                ErrorBanner(state.errorMessage)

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
                                Text("MK", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 12.sp, modifier = Modifier.weight(0.40f))
                                Text("Nama", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 12.sp, modifier = Modifier.weight(0.32f))
                            }
                            HorizontalDivider(color = SubtleDivider)
                            if (state.list.isEmpty()) {
                                EmptyStateView("Belum ada catatan presensi masuk.")
                            } else {
                                state.list.forEachIndexed { idx, p ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp, horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(p.tanggal.take(10), fontSize = 11.sp, color = PurpleInk, modifier = Modifier.weight(0.28f))
                                        Text(p.matakuliah, fontSize = 11.sp, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.40f))
                                        Text(p.nama, fontSize = 11.sp, color = MutedText, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.32f))
                                    }
                                    if (idx < state.list.lastIndex) {
                                        HorizontalDivider(color = SubtleDivider)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(84.dp))
            }

            FigmaPrimaryPillButton(
                text = "Cetak Gaji",
                onClick = onNavigateCetakGaji,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 16.dp)
                    .height(48.dp)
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
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                FigmaScreenHeader(
                    title = "Rekap Perolehan Gaji",
                    canNavigateBack = true,
                    onNavigateBack = onNavigateBack,
                    trailing = {
                        IconButton(onClick = {
                            rekapViewModel.loadArsip()
                            showArsipDialog = true
                        }) {
                            Icon(Icons.Filled.History, contentDescription = "Arsip Cetak", tint = PurplePrimary)
                        }
                    }
                )

                // Month range filter matching 31_admin_cetak_gaji: Bulan : [YYYY-MM] - [YYYY-MM] (unlimited year stepper)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Bulan :", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PurpleInk)
                    MonthPickerField(
                        value = state.bulanAwal,
                        onClick = { pickerTarget = MonthPickerTarget.AWAL },
                        modifier = Modifier.weight(1f)
                    )
                    Text("-", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PurpleInk)
                    MonthPickerField(
                        value = state.bulanAkhir,
                        onClick = { pickerTarget = MonthPickerTarget.AKHIR },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(10.dp))
                CompactSearchField(
                    query = state.searchQuery,
                    onQueryChange = { rekapViewModel.updateSearch(it) },
                    placeholder = "Cari nama, matakuliah, tahun ajaran..."
                )
                Spacer(Modifier.height(10.dp))
                ErrorBanner(state.errorMessage)
                if (!state.successMessage.isNullOrBlank()) {
                    Surface(color = BadgeActiveBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(state.successMessage!!, color = BadgeActiveText, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                }

                // 8-column table: Tanggal | Nama | MK | Semester | Tahun Ajaran | Status | Kehadiran | Gaji
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, LavenderBorder),
                    color = WhiteBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        Row(
                            modifier = Modifier
                                .width(780.dp)
                                .background(LavenderSurface)
                                .padding(vertical = 10.dp, horizontal = 10.dp)
                        ) {
                            Text("Tanggal", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.width(86.dp))
                            Text("Nama", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.width(116.dp))
                            Text("MK", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.width(140.dp))
                            Text("Semester", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.width(66.dp))
                            Text("Tahun Ajaran", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.width(92.dp))
                            Text("Status", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.width(86.dp))
                            Text("Kehadiran", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.width(74.dp))
                            Text("Gaji", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 11.sp, modifier = Modifier.width(100.dp))
                        }
                        HorizontalDivider(color = SubtleDivider, modifier = Modifier.width(780.dp))
                        if (state.isLoading && state.rows.isEmpty()) {
                            Box(modifier = Modifier.width(340.dp)) { LoadingBox() }
                        } else if (state.rows.isEmpty()) {
                            Box(modifier = Modifier.width(340.dp)) {
                                EmptyStateView("Tidak ada data kehadiran pada rentang bulan tersebut.")
                            }
                        } else {
                            state.rows.forEachIndexed { idx, r ->
                                Row(
                                    modifier = Modifier
                                        .width(780.dp)
                                        .padding(vertical = 10.dp, horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(r.tanggal.take(10), fontSize = 11.sp, color = MutedText, modifier = Modifier.width(86.dp))
                                    Text(r.nama, fontSize = 11.sp, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(116.dp))
                                    Text(r.matakuliah, fontSize = 11.sp, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(140.dp))
                                    Text("${r.semester}", fontSize = 11.sp, color = MutedText, modifier = Modifier.width(66.dp))
                                    Text(r.tahunAjaran, fontSize = 11.sp, color = MutedText, modifier = Modifier.width(92.dp))
                                    Text(r.statusPengajar, fontSize = 11.sp, color = PurpleHeaderInk, fontWeight = FontWeight.Medium, modifier = Modifier.width(86.dp))
                                    Text("${r.totalKehadiran}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = PurpleInk, modifier = Modifier.width(74.dp))
                                    Text(rekapViewModel.formatRupiah(r.totalGaji), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PurplePrimary, modifier = Modifier.width(100.dp))
                                }
                                if (idx < state.rows.lastIndex) {
                                    HorizontalDivider(color = SubtleDivider, modifier = Modifier.width(780.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Surface(
                    color = LavenderLight,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LavenderBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Pembayaran", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PurpleInk)
                        Text(rekapViewModel.formatRupiah(state.grandTotal), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PurplePrimary)
                    }
                }
                Spacer(Modifier.height(84.dp))
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                FigmaPrimaryPillButton(
                    text = "Cetak",
                    isLoading = state.isLoading,
                    onClick = { showExportDialog = true }
                )
            }
        }
    }

    if (showExportDialog) {
        ExportFormatDialog(
            title = "Cetak Rekap Perolehan Gaji",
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
            shape = RoundedCornerShape(20.dp),
            title = { Text("Arsip Cetak Gaji", fontWeight = FontWeight.Bold, color = PurpleInk) },
            text = {
                Column(modifier = Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.arsipList.isEmpty()) {
                        Text("Belum ada arsip pencetakan gaji.", fontSize = 13.sp, color = MutedText)
                    } else {
                        state.arsipList.forEach { a ->
                            Surface(color = LavenderLight, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, LavenderBorder)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${a.nama} • ${a.matakuliah}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PurpleInk)
                                        Text("${a.bulanAwal} s.d. ${a.bulanAkhir} • ${a.totalKehadiran}x = ${rekapViewModel.formatRupiah(a.totalGaji)}", fontSize = 11.sp, color = MutedText)
                                    }
                                    IconButton(onClick = { rekapViewModel.deleteArsip(a.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus arsip", tint = DangerRed, modifier = Modifier.size(18.dp))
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
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                ) { Text("Tutup") }
            }
        )
    }

    pickerTarget?.let { target ->
        val isStart = target == MonthPickerTarget.AWAL
        MonthYearPickerDialog(
            title = if (isStart) "Pilih Bulan Awal" else "Pilih Bulan Akhir",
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
                    contentDescription = "Pilih bulan",
                    tint = PurplePrimary
                )
            },
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PurplePrimary,
                unfocusedBorderColor = LavenderBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(RoundedCornerShape(10.dp))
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

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WhiteBg,
        shape = RoundedCornerShape(20.dp),
        title = { Text(title, fontWeight = FontWeight.Bold, color = PurpleInk) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LavenderLight,
                    border = BorderStroke(1.dp, LavenderBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { if (displayYear > 1970) displayYear -= 1 }) {
                            Icon(Icons.Filled.ChevronLeft, contentDescription = "Tahun sebelumnya", tint = PurplePrimary)
                        }
                        Text(
                            text = displayYear.toString(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PurpleInk
                        )
                        IconButton(onClick = { if (displayYear < 2199) displayYear += 1 }) {
                            Icon(Icons.Filled.ChevronRight, contentDescription = "Tahun berikutnya", tint = PurplePrimary)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PeriodDefaults.MONTH_SHORT_NAMES.chunked(3).forEachIndexed { rowIdx, monthLabels ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            monthLabels.forEachIndexed { colIdx, label ->
                                val monthNum = rowIdx * 3 + colIdx + 1
                                val candidateYm = PeriodDefaults.formatYearMonth(displayYear, monthNum)
                                val isSelected = candidateYm == initialYm
                                val isEnabled = minYm == null || candidateYm >= minYm
                                Surface(
                                    onClick = { if (isEnabled) onSelect(candidateYm) },
                                    enabled = isEnabled,
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        isSelected -> PurplePrimary
                                        isEnabled -> LavenderSurface
                                        else -> WhiteBg
                                    },
                                    border = BorderStroke(1.dp, if (isSelected) PurplePrimary else LavenderBorder),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = label,
                                        textAlign = TextAlign.Center,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = when {
                                            isSelected -> WhiteBg
                                            isEnabled -> PurpleInk
                                            else -> MutedText.copy(alpha = 0.4f)
                                        },
                                        modifier = Modifier.padding(vertical = 10.dp)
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
                Text("Periode Default", color = PurplePrimary, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, LavenderBorder)
            ) { Text("Batal", color = PurplePrimary) }
        }
    )
}
