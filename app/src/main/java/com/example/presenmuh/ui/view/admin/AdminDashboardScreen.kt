package com.example.presenmuh.ui.view.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presenmuh.ui.components.*
import com.example.presenmuh.ui.theme.*
import com.example.presenmuh.ui.viewmodel.DashboardViewModel
import java.text.NumberFormat
import java.util.Locale

private fun formatNominalDecimal(nominal: Long): String {
    val fmt = NumberFormat.getNumberInstance(Locale.Builder().setLanguage("id").setRegion("ID").build())
    return "${fmt.format(nominal)},00"
}

@Composable
fun AdminDashboardScreen(
    dashboardViewModel: DashboardViewModel,
    onSelectBottomTab: (AdminNavTab) -> Unit,
    onConfirmLogout: () -> Unit
) {
    val state by dashboardViewModel.adminState.collectAsState()

    var instrukturInput by remember { mutableStateOf("") }
    var asistenInput by remember { mutableStateOf("") }
    var confirmTarifStatus by remember { mutableStateOf<String?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        dashboardViewModel.loadAdminDashboard()
    }

    LaunchedEffect(state.tarifInstruktur, state.tarifAsisten) {
        instrukturInput = formatNominalDecimal(state.tarifInstruktur)
        asistenInput = formatNominalDecimal(state.tarifAsisten)
    }

    Scaffold(
        containerColor = WhiteBg,
        bottomBar = { AdminBottomNav(selectedTab = AdminNavTab.DASHBOARD, onSelect = onSelectBottomTab) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                FigmaLogoutPillButton(onClick = { showLogoutDialog = true })
            }

            FigmaScreenHeader(title = "Presensi Kehadiran Instruktur/Asdos")

            ErrorBanner(state.errorMessage)
            if (!state.successMessage.isNullOrBlank()) {
                Surface(
                    color = BadgeActiveBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.successMessage!!,
                        color = BadgeActiveText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            if (state.isLoading && state.attendanceSummary.isEmpty()) {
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
                            Text("Nama", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 12.sp, modifier = Modifier.weight(0.28f))
                            Text("MK", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 12.sp, modifier = Modifier.weight(0.32f))
                            Text("Kelas", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 12.sp, modifier = Modifier.weight(0.18f))
                            Text("Total Kehadiran", fontWeight = FontWeight.Bold, color = PurpleHeaderInk, fontSize = 12.sp, modifier = Modifier.weight(0.22f))
                        }
                        HorizontalDivider(color = SubtleDivider)
                        if (state.attendanceSummary.isEmpty()) {
                            EmptyStateView("Belum ada data penugasan pengajar.")
                        } else {
                            state.attendanceSummary.forEachIndexed { idx, row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp, horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(row.nama, fontSize = 12.sp, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.28f))
                                    Text(row.matakuliah, fontSize = 12.sp, color = PurpleInk, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.32f))
                                    Text(row.kelas, fontSize = 12.sp, color = MutedText, modifier = Modifier.weight(0.18f))
                                    Text("${row.totalKehadiran}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PurpleInk, modifier = Modifier.weight(0.22f))
                                }
                                if (idx < state.attendanceSummary.lastIndex) {
                                    HorizontalDivider(color = SubtleDivider)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "Penentuan Gaji",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = PurpleInk,
                modifier = Modifier.padding(bottom = 14.dp)
            )

            TarifInputRow(
                label = "Instruktur",
                value = instrukturInput,
                onValueChange = {
                    instrukturInput = it
                    dashboardViewModel.clearMessages()
                },
                onSaveClick = { confirmTarifStatus = "INSTRUKTUR" }
            )
            Spacer(Modifier.height(12.dp))
            TarifInputRow(
                label = "Asisten",
                value = asistenInput,
                onValueChange = {
                    asistenInput = it
                    dashboardViewModel.clearMessages()
                },
                onSaveClick = { confirmTarifStatus = "ASISTEN" }
            )

            Spacer(Modifier.height(28.dp))
        }
    }

    confirmTarifStatus?.let { status ->
        val label = if (status == "INSTRUKTUR") "Gaji Instruktur" else "Gaji Asisten"
        val rawText = if (status == "INSTRUKTUR") instrukturInput else asistenInput
        FigmaConfirmDialog(
            title = "Konfirmasi",
            message = "Anda yakin untuk menyimpan $label?",
            confirmText = "Simpan",
            onConfirm = {
                confirmTarifStatus = null
                val withoutDecimals = rawText.substringBefore(",").replace(".", "").trim()
                dashboardViewModel.updateTarif(status, withoutDecimals)
            },
            onDismiss = { confirmTarifStatus = null }
        )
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
private fun TarifInputRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    onSaveClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = PurpleInk,
            modifier = Modifier.width(84.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PurplePrimary,
                unfocusedBorderColor = LavenderBorder
            ),
            modifier = Modifier.weight(1f)
        )
        Surface(
            onClick = onSaveClick,
            color = PurplePrimary,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Simpan $label",
                    tint = WhiteBg
                )
            }
        }
    }
}
