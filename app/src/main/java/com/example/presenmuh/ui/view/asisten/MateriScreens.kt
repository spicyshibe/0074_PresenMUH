package com.example.presenmuh.ui.view.asisten

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.presenmuh.R
import com.example.presenmuh.data.model.MateriDto
import com.example.presenmuh.ui.components.*
import com.example.presenmuh.ui.viewmodel.MateriViewModel

@Composable
fun MateriListScreen(
    jadwalId: Int,
    viewModel: MateriViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToForm: (Int, Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var deleteTarget by remember { mutableStateOf<MateriDto?>(null) }

    LaunchedEffect(jadwalId) {
        viewModel.loadTopics(jadwalId)
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = stringResource(R.string.title_materi_list),
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToForm(jadwalId, 0) }) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah Materi")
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
            SearchBarField(
                query = state.searchQuery,
                onQueryChange = { viewModel.loadTopics(jadwalId, query = it) },
                placeholder = "Cari judul atau nomor pertemuan..."
            )
            ErrorBanner(state.errorMessage)

            if (state.isLoading) {
                LoadingBox()
            } else if (state.topics.isEmpty()) {
                EmptyStateView("Belum ada materi pada jadwal ini.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.topics, key = { it.id }) { m ->
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Pertemuan ${m.pertemuanKe}: ${m.judulMateri}", fontWeight = FontWeight.Bold)
                                    if (!m.deskripsi.isNullOrBlank()) {
                                        Text(m.deskripsi, style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (!m.dynamicFields.isNullOrEmpty()) {
                                        Text(
                                            text = m.dynamicFields.entries.joinToString(" • ") { "${it.key}: ${it.value}" },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                                Row {
                                    IconButton(onClick = { onNavigateToForm(jadwalId, m.id) }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit")
                                    }
                                    IconButton(onClick = { deleteTarget = m }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    deleteTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Hapus Judul Materi",
            message = "Hapus materi Pertemuan ${target.pertemuanKe}: ${target.judulMateri}?",
            onConfirm = {
                viewModel.deleteTopic(target.id, jadwalId)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
fun MateriFormScreen(
    jadwalId: Int,
    materiId: Int,
    viewModel: MateriViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val isEdit = materiId > 0

    var pertemuanKe by remember { mutableStateOf("1") }
    var judulMateri by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var dynamicFields by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }

    LaunchedEffect(materiId) {
        viewModel.clearError()
        viewModel.loadTopicDetail(materiId)
    }

    LaunchedEffect(state.selectedTopic) {
        val m = state.selectedTopic
        if (isEdit && m != null && m.id == materiId) {
            pertemuanKe = m.pertemuanKe.toString()
            judulMateri = m.judulMateri
            deskripsi = m.deskripsi ?: ""
            dynamicFields = m.dynamicFields?.entries?.map { it.key to it.value } ?: emptyList()
        }
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = if (isEdit) "Edit Judul Materi" else "Tambah Materi (1–8)",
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

            OutlinedTextField(
                value = pertemuanKe,
                onValueChange = { pertemuanKe = it },
                label = { Text("Pertemuan Ke- (1 s.d. 8)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = judulMateri,
                onValueChange = { judulMateri = it },
                label = { Text("Judul Materi Perkuliahan") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = deskripsi,
                onValueChange = { deskripsi = it },
                label = { Text("Deskripsi / Silabus Singkat") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            DynamicFieldsEditor(fields = dynamicFields, onFieldsChange = { dynamicFields = it })

            Button(
                onClick = {
                    viewModel.saveTopic(
                        materiId = if (isEdit) materiId else null,
                        jadwalId = jadwalId,
                        pertemuanKeText = pertemuanKe,
                        judulMateri = judulMateri,
                        deskripsi = deskripsi,
                        dynamicFields = dynamicFields.toDynamicFieldsMap(),
                        onSaved = onNavigateBack
                    )
                },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(if (isEdit) "Simpan Perubahan" else "Simpan Materi")
            }
        }
    }
}
