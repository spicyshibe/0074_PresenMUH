package com.example.presenmuh.ui.view.asisten

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.presenmuh.R
import com.example.presenmuh.data.model.PresensiDto
import com.example.presenmuh.ui.components.*
import com.example.presenmuh.ui.theme.BadgeInfoBg
import com.example.presenmuh.ui.theme.BadgeInfoText
import com.example.presenmuh.ui.viewmodel.PresensiViewModel

@Composable
fun PresensiListScreen(
    jadwalId: Int,
    viewModel: PresensiViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToForm: (Int, Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var resetTarget by remember { mutableStateOf<PresensiDto?>(null) }

    LaunchedEffect(jadwalId) {
        viewModel.loadHistory(jadwalId)
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = stringResource(R.string.title_presensi_list),
                canNavigateBack = true,
                navigateUp = onNavigateBack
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
                colors = CardDefaults.cardColors(containerColor = BadgeInfoBg),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Presensi terbentuk otomatis dari daftar sesi di Atur Pertemuan. Ketuk pertemuan untuk mengisi atau memperbarui kehadiran.",
                    color = BadgeInfoText,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }

            SearchBarField(
                query = state.searchQuery,
                onQueryChange = { viewModel.loadHistory(jadwalId, query = it) },
                placeholder = "Cari pertemuan, materi, tanggal, atau status..."
            )
            ErrorBanner(state.errorMessage)

            if (state.isLoading) {
                LoadingBox()
            } else if (state.sessions.isEmpty()) {
                EmptyStateView("Belum ada sesi presensi. Tambahkan sesi pada menu Atur Pertemuan.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.sessions, key = { it.id }) { s ->
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToForm(s.idJadwal, s.id) }
                        ) {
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
                                        val materiTitle = s.judulMateri.ifBlank { "Belum ada judul materi" }
                                        Text(
                                            text = "Pertemuan ${s.pertemuanKe} • $materiTitle",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = "${s.matakuliah ?: "Jadwal"} (${s.kelas ?: "-"})" +
                                                (s.namaAsisten?.let { " • $it" } ?: ""),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    StatusBadge(s.statusKehadiran)
                                }

                                val hariLabel = s.hariPertemuan?.let { "$it, " } ?: ""
                                val masukText = s.jamMasuk?.take(5)?.let { "$it WIB" } ?: "-"
                                val keluarText = s.jamKeluar?.take(5)?.let { "$it WIB" } ?: "-"
                                Text(
                                    text = "Tanggal: $hariLabel${s.tanggal.take(10)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Masuk: $masukText • Keluar: $keluarText",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (!s.catatanKegiatan.isNullOrBlank()) {
                                    Text(
                                        text = "Deskripsi: ${s.catatanKegiatan}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                    IconButton(onClick = { onNavigateToForm(s.idJadwal, s.id) }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Perbarui Presensi")
                                    }
                                    if (s.statusKehadiran != "BELUM_ABSEN") {
                                        IconButton(onClick = { resetTarget = s }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Reset Presensi", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    resetTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Reset Presensi Pertemuan",
            message = "Reset presensi Pertemuan ${target.pertemuanKe} (${target.tanggal.take(10)}) kembali ke BELUM_ABSEN? Perhitungan gaji asisten akan otomatis diperbarui.",
            onConfirm = {
                viewModel.resetSession(target.id, jadwalId)
                resetTarget = null
            },
            onDismiss = { resetTarget = null }
        )
    }
}

@Composable
fun PresensiFormScreen(
    presensiId: Int,
    viewModel: PresensiViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    var statusKehadiran by remember { mutableStateOf("HADIR") }
    var jamMasuk by remember { mutableStateOf("") }
    var jamKeluar by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }

    val attendanceOptions = listOf("HADIR", "IZIN", "SAKIT")

    LaunchedEffect(presensiId) {
        viewModel.clearError()
        viewModel.loadDetail(presensiId)
    }

    LaunchedEffect(state.selectedSession) {
        val s = state.selectedSession
        if (s != null && s.id == presensiId) {
            statusKehadiran = if (s.statusKehadiran in attendanceOptions) s.statusKehadiran else "HADIR"
            jamMasuk = s.jamMasuk?.take(5) ?: ""
            jamKeluar = s.jamKeluar?.take(5) ?: ""
            deskripsi = s.catatanKegiatan ?: ""
        }
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = stringResource(R.string.title_presensi_form),
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ErrorBanner(state.errorMessage)

            if (state.isLoading && state.selectedSession == null) {
                LoadingBox()
            } else {
                state.selectedSession?.let { s ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${s.matakuliah ?: "Mata Kuliah"} (${s.kelas ?: "-"}) • Pertemuan ${s.pertemuanKe}",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Materi: ${s.judulMateri.ifBlank { "-" }}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                            val jamJadwal = if (!s.jadwalJamMulai.isNullOrBlank() && !s.jadwalJamSelesai.isNullOrBlank()) {
                                " • ${s.jadwalJamMulai.take(5)}-${s.jadwalJamSelesai.take(5)} WIB"
                            } else ""
                            val ruang = s.ruangan?.let { " ($it)" } ?: ""
                            Text(
                                text = "Tanggal: ${s.tanggal.take(10)} (otomatis mengikuti jadwal sesi/pertemuan)$jamJadwal$ruang",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                Text("Status Kehadiran:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    attendanceOptions.forEach { opt ->
                        FilterChip(
                            selected = statusKehadiran == opt,
                            onClick = { statusKehadiran = opt },
                            label = { Text(opt) }
                        )
                    }
                }
                Text(
                    text = "Hanya status HADIR yang dihitung dalam honorarium 8 pertemuan.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = jamMasuk,
                    onValueChange = { jamMasuk = it },
                    label = { Text("Jam Masuk (HH:MM WIB)") },
                    trailingIcon = {
                        IconButton(onClick = { jamMasuk = viewModel.currentWibTimeHhMm() }) {
                            Icon(Icons.Filled.AccessTime, contentDescription = "Isi Jam Masuk Sekarang (WIB)")
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = jamKeluar,
                    onValueChange = { jamKeluar = it },
                    label = { Text("Jam Keluar (HH:MM WIB)") },
                    trailingIcon = {
                        IconButton(onClick = { jamKeluar = viewModel.currentWibTimeHhMm() }) {
                            Icon(Icons.Filled.AccessTime, contentDescription = "Isi Jam Keluar Sekarang (WIB)")
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Deskripsi") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        viewModel.updateSession(
                            presensiId = presensiId,
                            statusKehadiran = statusKehadiran,
                            jamMasuk = jamMasuk,
                            jamKeluar = jamKeluar,
                            deskripsi = deskripsi,
                            onSaved = onNavigateBack
                        )
                    },
                    enabled = !state.isLoading,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Simpan Presensi Asisten")
                }
            }
        }
    }
}
