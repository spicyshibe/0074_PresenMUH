package com.example.presenmuh.ui.view.asisten

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import java.util.Locale

private enum class TimePickerTarget {
    JAM_MASUK,
    JAM_KELUAR
}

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

@OptIn(ExperimentalMaterial3Api::class)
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
    var activeTimePicker by remember { mutableStateOf<TimePickerTarget?>(null) }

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

                val minJamMulai = state.selectedSession?.jadwalJamMulai?.take(5)
                val isJamMasukInvalid =
                    jamMasuk.isNotBlank() && !minJamMulai.isNullOrBlank() && jamMasuk < minJamMulai

                PresensiTimeField(
                    value = jamMasuk,
                    label = "Jam Masuk (HH:MM WIB)",
                    supportingText = if (isJamMasukInvalid) {
                        "Jam masuk tidak boleh kurang dari $minJamMulai WIB"
                    } else {
                        minJamMulai?.let { "Minimal $it WIB sesuai jadwal sesi" }
                    },
                    isError = isJamMasukInvalid,
                    onOpenPicker = { activeTimePicker = TimePickerTarget.JAM_MASUK }
                )

                PresensiTimeField(
                    value = jamKeluar,
                    label = "Jam Keluar (HH:MM WIB)",
                    onOpenPicker = { activeTimePicker = TimePickerTarget.JAM_KELUAR }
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

    activeTimePicker?.let { target ->
        val isMasuk = target == TimePickerTarget.JAM_MASUK
        val minJamMulai = state.selectedSession?.jadwalJamMulai?.take(5)
        PresensiTimePickerDialog(
            title = if (isMasuk) "Pilih Jam Masuk (WIB)" else "Pilih Jam Keluar (WIB)",
            initialTime = if (isMasuk) jamMasuk else jamKeluar,
            fallbackWibTime = viewModel.currentWibTimeHhMm(),
            infoText = if (isMasuk) minJamMulai?.let { "Minimal jam masuk: $it WIB" } else null,
            onConfirm = { picked ->
                if (isMasuk) jamMasuk = picked else jamKeluar = picked
                viewModel.clearError()
                activeTimePicker = null
            },
            onUseNow = {
                val now = viewModel.currentWibTimeHhMm()
                if (isMasuk) jamMasuk = now else jamKeluar = now
                viewModel.clearError()
                activeTimePicker = null
            },
            onDismiss = { activeTimePicker = null }
        )
    }
}

@Composable
private fun PresensiTimeField(
    value: String,
    label: String,
    supportingText: String? = null,
    isError: Boolean = false,
    onOpenPicker: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                onOpenPicker()
            }
        }
    }

    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        interactionSource = interactionSource,
        label = { Text(label) },
        placeholder = { Text("Ketuk untuk memilih jam") },
        supportingText = supportingText?.let { msg -> { Text(msg) } },
        isError = isError,
        trailingIcon = {
            IconButton(onClick = onOpenPicker) {
                Icon(Icons.Filled.AccessTime, contentDescription = label)
            }
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PresensiTimePickerDialog(
    title: String,
    initialTime: String,
    fallbackWibTime: String,
    infoText: String? = null,
    onConfirm: (String) -> Unit,
    onUseNow: () -> Unit,
    onDismiss: () -> Unit
) {
    val (initHour, initMinute) = remember(initialTime, fallbackWibTime) {
        parseHourMinute(initialTime, fallbackWibTime)
    }
    val timePickerState = rememberTimePickerState(
        initialHour = initHour,
        initialMinute = initMinute,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                infoText?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                TimePicker(state = timePickerState)
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onUseNow) {
                    Text("Sekarang")
                }
                Button(
                    onClick = {
                        val formatted = String.format(Locale.US, "%02d:%02d", timePickerState.hour, timePickerState.minute)
                        onConfirm(formatted)
                    }
                ) {
                    Text("Pilih")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

private fun parseHourMinute(raw: String, fallback: String): Pair<Int, Int> {
    fun tryParse(text: String): Pair<Int, Int>? {
        val parts = text.trim().split(":")
        if (parts.size < 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        return if (h in 0..23 && m in 0..59) h to m else null
    }
    return tryParse(raw) ?: tryParse(fallback) ?: (8 to 0)
}
