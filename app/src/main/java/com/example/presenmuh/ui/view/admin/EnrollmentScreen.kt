package com.example.presenmuh.ui.view.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.presenmuh.R
import com.example.presenmuh.data.model.EnrollmentDto
import com.example.presenmuh.ui.components.*
import com.example.presenmuh.ui.viewmodel.EnrollmentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnrollmentScreen(
    viewModel: EnrollmentViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showEnrollDialog by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<EnrollmentDto?>(null) }
    var scheduleExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadInitialData()
    }

    val selectedJadwal = state.schedules.find { it.id == state.selectedJadwalId }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = stringResource(R.string.title_enrollment),
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        floatingActionButton = {
            if (selectedJadwal != null) {
                FloatingActionButton(onClick = { showEnrollDialog = true }) {
                    Icon(Icons.Filled.Add, contentDescription = "Enroll Siswa")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = scheduleExpanded,
                onExpandedChange = { scheduleExpanded = !scheduleExpanded }
            ) {
                OutlinedTextField(
                    value = selectedJadwal?.let { "${it.matakuliah} (${it.kelas})" } ?: "Pilih Jadwal Kelas",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Jadwal Kelas") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = scheduleExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = scheduleExpanded,
                    onDismissRequest = { scheduleExpanded = false }
                ) {
                    state.schedules.forEach { jadwal ->
                        DropdownMenuItem(
                            text = { Text("${jadwal.matakuliah} (${jadwal.kelas}) - ${jadwal.hari}") },
                            onClick = {
                                viewModel.selectJadwal(jadwal.id)
                                scheduleExpanded = false
                            }
                        )
                    }
                }
            }

            SearchBarField(
                query = state.searchQuery,
                onQueryChange = { viewModel.loadEnrollments(query = it) },
                placeholder = "Cari siswa terdaftar (nama/NIM/status)..."
            )
            ErrorBanner(state.errorMessage)

            if (state.isLoading) {
                LoadingBox()
            } else if (state.enrollments.isEmpty()) {
                EmptyStateView("Belum ada siswa yang di-enroll pada kelas ini.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.enrollments, key = { it.id }) { enroll ->
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(enroll.namaSiswa ?: "-", fontWeight = FontWeight.Bold)
                                    Text("NIM: ${enroll.nimSiswa ?: "-"} | Tgl: ${enroll.tanggalEnroll}", style = MaterialTheme.typography.bodySmall)
                                    StatusBadge(status = enroll.status)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = enroll.status == "AKTIF",
                                        onCheckedChange = { viewModel.toggleStatus(enroll) }
                                    )
                                    IconButton(onClick = { deleteTarget = enroll }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Unenroll", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEnrollDialog) {
        val enrolledIds = state.enrollments.map { it.idSiswa }.toSet()
        val candidates = state.allStudents.filter { it.id !in enrolledIds }
        var selectedStudentId by remember { mutableStateOf(candidates.firstOrNull()?.id) }
        var catatan by remember { mutableStateOf("") }
        var studentDropdown by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showEnrollDialog = false },
            title = { Text("Enroll Siswa ke Kelas", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (candidates.isEmpty()) {
                        Text("Semua siswa sudah terdaftar di jadwal ini.")
                    } else {
                        ExposedDropdownMenuBox(
                            expanded = studentDropdown,
                            onExpandedChange = { studentDropdown = !studentDropdown }
                        ) {
                            val chosen = candidates.find { it.id == selectedStudentId }
                            OutlinedTextField(
                                value = chosen?.let { "${it.nama} (${it.nomorInduk})" } ?: "Pilih Siswa",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Siswa") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = studentDropdown) },
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = studentDropdown,
                                onDismissRequest = { studentDropdown = false }
                            ) {
                                candidates.forEach { s ->
                                    DropdownMenuItem(
                                        text = { Text("${s.nama} (${s.nomorInduk})") },
                                        onClick = {
                                            selectedStudentId = s.id
                                            studentDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = catatan,
                            onValueChange = { catatan = it },
                            label = { Text("Catatan (opsional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "Status awal otomatis NONAKTIF hingga Anda aktifkan.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                if (candidates.isNotEmpty() && selectedStudentId != null) {
                    Button(onClick = {
                        viewModel.enrollStudent(selectedStudentId!!, catatan)
                        showEnrollDialog = false
                    }) {
                        Text("Daftarkan")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showEnrollDialog = false }) { Text("Batal") }
            }
        )
    }

    deleteTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Unenroll Siswa",
            message = "Keluarkan ${target.namaSiswa} dari kelas ini?",
            onConfirm = {
                viewModel.deleteEnrollment(target.id)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}
