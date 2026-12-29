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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConfig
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
                .consumeWindowInsets(innerPadding)
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Dimens.Space24, vertical = Dimens.SpaceVerticalLogin),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(Dimens.SizeBrandBox)
                        .clip(RoundedCornerShape(Dimens.RadiusLg))
                        .background(PurplePrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.EventAvailable,
                        contentDescription = stringResource(R.string.cd_app_logo),
                        tint = WhiteBg,
                        modifier = Modifier.size(Dimens.IconLogoApp)
                    )
                }

                Spacer(Modifier.height(Dimens.Space14))
                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = Dimens.TextBrand,
                    fontWeight = FontWeight.Bold,
                    color = PurpleInk
                )
                Spacer(Modifier.height(Dimens.SpaceXs))
                Text(
                    text = stringResource(R.string.login_subtitle),
                    fontSize = Dimens.TextBase,
                    color = MutedText
                )

                Spacer(Modifier.height(Dimens.Space26))
                ErrorBanner(state.errorMessage)
                if (state.errorMessage != null) Spacer(Modifier.height(Dimens.Space12))

                FigmaLabeledField(
                    label = stringResource(R.string.label_username),
                    value = username,
                    onValueChange = {
                        username = it
                        authViewModel.clearError()
                    },
                    placeholder = stringResource(R.string.hint_username)
                )
                Spacer(Modifier.height(Dimens.Space14))

                FigmaLabeledField(
                    label = stringResource(R.string.label_password),
                    value = password,
                    onValueChange = {
                        password = it
                        authViewModel.clearError()
                    },
                    placeholder = stringResource(R.string.hint_password),
                    isPassword = true
                )
                Spacer(Modifier.height(Dimens.Space24))

                FigmaPrimaryPillButton(
                    text = stringResource(R.string.btn_login),
                    onClick = { authViewModel.login(username, password) },
                    enabled = username.isNotBlank() && password.isNotBlank(),
                    isLoading = state.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimens.SizeBtnHeight)
                )

                Spacer(Modifier.height(Dimens.SpaceXl))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space10)
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo_umy),
                        contentDescription = stringResource(R.string.cd_umy_logo),
                        modifier = Modifier.size(Dimens.IconLogoUmy)
                    )
                    Text(
                        text = stringResource(R.string.footer_umy),
                        fontSize = Dimens.TextSm,
                        color = MutedText
                    )
                }
            }

            // Place after scrollable Column so full-screen pointer input doesn't swallow top-right taps
            IconButton(
                onClick = { showServerDialog = true },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(Dimens.Space12)
            ) {
                Icon(
                    imageVector = Icons.Filled.Dns,
                    contentDescription = stringResource(R.string.cd_server_settings),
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
            shape = RoundedCornerShape(Dimens.RadiusDialog),
            title = {
                Text(
                    stringResource(R.string.dialog_server_title),
                    fontWeight = FontWeight.Bold,
                    color = PurpleInk
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)) {
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text(stringResource(R.string.label_base_url)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)) {
                        AssistChip(
                            onClick = { urlInput = AppConfig.defaultBaseUrl },
                            label = { Text(stringResource(R.string.chip_vercel_cloud)) }
                        )
                        AssistChip(
                            onClick = { urlInput = AppConfig.emulatorBaseUrl },
                            label = { Text(stringResource(R.string.chip_emulator_local)) }
                        )
                    }
                    AssistChip(
                        onClick = { urlInput = AppConfig.usbBaseUrl },
                        label = { Text(stringResource(R.string.chip_usb_local)) }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        authViewModel.updateServerBaseUrl(urlInput)
                        showServerDialog = false
                    },
                    shape = RoundedCornerShape(Dimens.RadiusPill),
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                ) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showServerDialog = false },
                    shape = RoundedCornerShape(Dimens.RadiusPill),
                    border = BorderStroke(Dimens.StrokeHairline, LavenderBorder)
                ) { Text(stringResource(R.string.action_cancel), color = PurplePrimary) }
            }
        )
    }
}
