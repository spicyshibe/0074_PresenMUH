package com.example.presenmuh.ui.view.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.presenmuh.R
import com.example.presenmuh.ui.components.*
import com.example.presenmuh.ui.viewmodel.SiswaViewModel

@Composable
fun AsistenManageScreen(
    viewModel: SiswaViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadUsers(role = "ASISTEN")
    }

    Scaffold(
        topBar = {
            PresenTopAppBar(
                title = stringResource(R.string.title_asisten_manage),
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah Asisten")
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
                onQueryChange = { viewModel.loadUsers(role = "ASISTEN", query = it) },
                placeholder = "Cari nama atau NIM asisten..."
            )
            ErrorBanner(state.errorMessage)

            if (state.isLoading) {
                LoadingBox()
            } else if (state.users.isEmpty()) {
                EmptyStateView("Belum ada data asisten.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.users, key = { it.id }) { asisten ->
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(asisten.nama, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("NIM: ${asisten.nomorInduk} | ${asisten.username}", style = MaterialTheme.typography.bodySmall)
                                Text("${asisten.email} | ${asisten.noHp}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var username by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var nama by remember { mutableStateOf("") }
        var nomorInduk by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var noHp by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Tambah User Asisten Baru", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Lengkap") }, singleLine = true)
                    OutlinedTextField(value = nomorInduk, onValueChange = { nomorInduk = it }, label = { Text("NIM") }, singleLine = true)
                    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, singleLine = true)
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                    OutlinedTextField(value = noHp, onValueChange = { noHp = it }, label = { Text("No. HP") }, singleLine = true)
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password (min. 6)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.saveUser(
                        userId = null,
                        role = "ASISTEN",
                        username = username,
                        password = password,
                        nama = nama,
                        nomorInduk = nomorInduk,
                        email = email,
                        noHp = noHp,
                        dynamicFields = null
                    ) {
                        showCreateDialog = false
                        viewModel.loadUsers(role = "ASISTEN")
                    }
                }) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Batal") }
            }
        )
    }
}
