package com.example.presenmuh.ui.view.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presenmuh.R
import com.example.presenmuh.ui.components.ErrorBanner
import com.example.presenmuh.ui.components.FigmaLabeledField
import com.example.presenmuh.ui.components.FigmaPrimaryPillButton
import com.example.presenmuh.ui.theme.*
import com.example.presenmuh.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onAuthenticated: (String) -> Unit
) {
    val state by authViewModel.uiState.collectAsState()
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showServerDialog by remember { mutableStateOf(false) }

    LaunchedEffect(state.authenticatedRole) {
        val role = state.authenticatedRole
        if (!role.isNullOrBlank()) {
            authViewModel.consumeAuthenticatedRole()
            onAuthenticated(role)
        }
    }

    Scaffold(
        containerColor = WhiteBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 56.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(PurplePrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.EventAvailable,
                        contentDescription = "PresenMUH Logo",
                        tint = WhiteBg,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "PresenMUH",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurpleInk
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Silakan masuk ke akun Anda",
                    fontSize = 14.sp,
                    color = MutedText
                )

                Spacer(Modifier.height(26.dp))
                ErrorBanner(state.errorMessage)
                if (!state.errorMessage.isNullOrBlank()) Spacer(Modifier.height(12.dp))

                FigmaLabeledField(
                    label = "Username",
                    value = username,
                    onValueChange = {
                        username = it
                        authViewModel.clearError()
                    },
                    placeholder = "Masukkan username"
                )
                Spacer(Modifier.height(14.dp))

                FigmaLabeledField(
                    label = "Password",
                    value = password,
                    onValueChange = {
                        password = it
                        authViewModel.clearError()
                    },
                    placeholder = "Masukkan password",
                    isPassword = true
                )
                Spacer(Modifier.height(24.dp))

                FigmaPrimaryPillButton(
                    text = "Masuk",
                    onClick = { authViewModel.login(username, password) },
                    enabled = username.isNotBlank() && password.isNotBlank(),
                    isLoading = state.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                )

                Spacer(Modifier.height(32.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo_umy),
                        contentDescription = "Logo UMY",
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "Universitas Muhammadiyah Yogyakarta",
                        fontSize = 12.sp,
                        color = MutedText
                    )
                }
            }

            // Place after scrollable Column so full-screen pointer input doesn't swallow top-right taps
            IconButton(
                onClick = { showServerDialog = true },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Dns,
                    contentDescription = "Atur URL Server",
                    tint = MutedText
                )
            }
        }
    }

    if (showServerDialog) {
        var urlInput by remember(state.serverBaseUrl) { mutableStateOf(state.serverBaseUrl) }
        AlertDialog(
            onDismissRequest = { showServerDialog = false },
            containerColor = WhiteBg,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Alamat Server API", fontWeight = FontWeight.Bold, color = PurpleInk) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("Base URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(
                            onClick = { urlInput = "https://0074-api-presen-muh-mu.vercel.app/" },
                            label = { Text("Vercel Cloud") }
                        )
                        AssistChip(
                            onClick = { urlInput = "http://10.0.2.2:3000/" },
                            label = { Text("Emulator Lokal") }
                        )
                    }
                    AssistChip(
                        onClick = { urlInput = "http://127.0.0.1:3000/" },
                        label = { Text("USB Lokal") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        authViewModel.updateServerBaseUrl(urlInput)
                        showServerDialog = false
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                ) { Text("Simpan") }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showServerDialog = false },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, LavenderBorder)
                ) { Text("Batal", color = PurplePrimary) }
            }
        )
    }
}
