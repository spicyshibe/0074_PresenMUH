package com.example.presenmuh.ui.view.admin

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.presenmuh.R
import com.example.presenmuh.data.model.UserDto
import com.example.presenmuh.ui.components.*
import com.example.presenmuh.ui.viewmodel.SiswaViewModel

@Composable
fun SiswaListScreen(
    viewModel: SiswaViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToForm: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var deleteTarget by remember { mutableStateOf<UserDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadUsers(role = "SISWA")
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = stringResource(R.string.title_siswa_list),
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onNavigateToForm(0) }) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah Siswa")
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
                onQueryChange = { viewModel.loadUsers(role = "SISWA", query = it) },
                placeholder = "Cari nama atau NIM siswa..."
            )
            ErrorBanner(state.errorMessage)

            if (state.isLoading) {
                LoadingBox()
            } else if (state.users.isEmpty()) {
                EmptyStateView("Belum ada data siswa.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.users, key = { it.id }) { siswa ->
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToForm(siswa.id) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(siswa.nama, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text("NIM: ${siswa.nomorInduk} | ${siswa.username}", style = MaterialTheme.typography.bodySmall)
                                    Text("${siswa.email} | ${siswa.noHp}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (!siswa.dynamicFields.isNullOrEmpty()) {
                                        Text(
                                            text = siswa.dynamicFields.entries.joinToString(" • ") { "${it.key}: ${it.value}" },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                                Row {
                                    IconButton(onClick = { onNavigateToForm(siswa.id) }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit")
                                    }
                                    IconButton(onClick = { deleteTarget = siswa }) {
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
            title = "Hapus Akun Siswa",
            message = "Apakah Anda yakin ingin menghapus ${target.nama} (${target.nomorInduk})?",
            onConfirm = {
                viewModel.deleteUser(target.id, roleToReload = "SISWA")
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
fun SiswaFormScreen(
    userId: Int,
    viewModel: SiswaViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val isEdit = userId > 0

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var nomorInduk by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var noHp by remember { mutableStateOf("") }
    var dynamicFields by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }

    LaunchedEffect(userId) {
        viewModel.clearMessages()
        viewModel.loadUserDetail(userId)
    }

    LaunchedEffect(state.selectedUser) {
        val u = state.selectedUser
        if (isEdit && u != null && u.id == userId) {
            username = u.username
            nama = u.nama
            nomorInduk = u.nomorInduk
            email = u.email
            noHp = u.noHp
            dynamicFields = u.dynamicFields?.entries?.map { it.key to it.value } ?: emptyList()
        }
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = if (isEdit) "Edit Data Siswa" else "Tambah Siswa Baru",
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

            if (!isEdit) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama Lengkap") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = nomorInduk,
                onValueChange = { nomorInduk = it },
                label = { Text("NIM") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = noHp,
                onValueChange = { noHp = it },
                label = { Text("No. HP") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(if (isEdit) "Password Baru (opsional)" else "Password (min. 6 karakter)") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            DynamicFieldsEditor(
                fields = dynamicFields,
                onFieldsChange = { dynamicFields = it }
            )

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    viewModel.saveUser(
                        userId = if (isEdit) userId else null,
                        role = "SISWA",
                        username = username,
                        password = password,
                        nama = nama,
                        nomorInduk = nomorInduk,
                        email = email,
                        noHp = noHp,
                        dynamicFields = dynamicFields.toDynamicFieldsMap(),
                        onSaved = onNavigateBack
                    )
                },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(if (isEdit) "Simpan Perubahan" else "Tambah Siswa")
            }
        }
    }
}
