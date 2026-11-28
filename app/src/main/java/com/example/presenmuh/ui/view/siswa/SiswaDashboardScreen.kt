package com.example.presenmuh.ui.view.siswa

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.presenmuh.R
import com.example.presenmuh.data.model.SiswaAttendanceHistoryDto
import com.example.presenmuh.data.model.SiswaClassDto
import com.example.presenmuh.ui.components.*
import com.example.presenmuh.ui.viewmodel.SiswaPortalViewModel

@Composable
fun SiswaDashboardScreen(
    namaSiswa: String,
    nomorInduk: String,
    viewModel: SiswaPortalViewModel,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        viewModel.loadPortal()
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = stringResource(R.string.title_siswa_dashboard),
                canNavigateBack = false,
                actions = {
                    IconButton(onClick = { viewModel.loadPortal() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Muat ulang")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Selamat datang, $namaSiswa",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "NIM: $nomorInduk • Peran: SISWA (Portal Mahasiswa)",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Kelas Saya (${state.classes.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Riwayat Presensi") }
                )
            }

            ErrorBanner(state.errorMessage)

            if (state.isLoading) {
                LoadingBox()
            } else if (selectedTab == 0) {
                if (state.classes.isEmpty()) {
                    EmptyStateView("Anda belum terdaftar pada kelas praktikum mana pun. Hubungi Admin untuk enrollment.")
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.classes, key = { it.enrollmentId }) { kelas ->
                            SiswaClassCard(
                                item = kelas,
                                onViewHistory = {
                                    viewModel.filterByClass(kelas.idJadwal)
                                    selectedTab = 1
                                }
                            )
                        }
                    }
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = state.selectedJadwalId == null,
                            onClick = { viewModel.filterByClass(null) },
                            label = { Text("Semua Kelas") }
                        )
                    }
                    items(state.classes, key = { it.idJadwal }) { kelas ->
                        FilterChip(
                            selected = state.selectedJadwalId == kelas.idJadwal,
                            onClick = { viewModel.filterByClass(kelas.idJadwal) },
                            label = { Text("${kelas.matakuliah} (${kelas.kelas})") }
                        )
                    }
                }

                if (state.attendanceHistory.isEmpty()) {
                    EmptyStateView("Belum ada catatan presensi untuk filter kelas ini.")
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.attendanceHistory, key = { it.id }) { record ->
                            SiswaAttendanceCard(record)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SiswaClassCard(
    item: SiswaClassDto,
    onViewHistory: () -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${item.matakuliah} (${item.kelas})",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "${item.hari}, ${item.jamMulai.take(5)}-${item.jamSelesai.take(5)} • ${item.ruangan}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusBadge(item.statusEnrollment)
            }
            Text(
                text = "Asisten: ${item.namaAsisten} • Target: ${item.targetPertemuan} pertemuan",
                style = MaterialTheme.typography.bodySmall
            )
            if (item.tanggalEnroll.isNotBlank()) {
                Text(
                    text = "Terdaftar sejak: ${item.tanggalEnroll.take(10)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!item.catatanEnroll.isNullOrBlank()) {
                Text(
                    text = "Catatan: ${item.catatanEnroll}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(
                onClick = onViewHistory,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.History, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Lihat Riwayat Presensi Kelas Ini")
            }
        }
    }
}

@Composable
private fun SiswaAttendanceCard(record: SiswaAttendanceHistoryDto) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${record.matakuliah} (${record.kelas}) • Pertemuan ${record.pertemuanKe}",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(record.statusKehadiran)
            }
            Text(
                text = "Tanggal: ${record.tanggal.take(10)} • Jam: ${record.jamMasuk.take(5)} WIB",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Asisten: ${record.namaAsisten}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!record.catatanKegiatan.isNullOrBlank()) {
                Text(
                    text = "Kegiatan: ${record.catatanKegiatan}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (!record.keterangan.isNullOrBlank()) {
                Text(
                    text = "Keterangan: ${record.keterangan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
