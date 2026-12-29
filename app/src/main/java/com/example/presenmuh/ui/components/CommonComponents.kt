package com.example.presenmuh.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.ui.common.UiText
import com.example.presenmuh.ui.theme.*

@Composable
fun SearchBarField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String? = null,
    modifier: Modifier = Modifier
) {
    val effectivePlaceholder = placeholder ?: stringResource(R.string.search_data_placeholder)
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(effectivePlaceholder) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.action_search)) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_clear_search))
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(Dimens.RadiusMd),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status.uppercase()) {
        AppConstants.StatusBadge.AKTIF,
        AppConstants.StatusBadge.HADIR,
        AppConstants.StatusBadge.SUDAH_DIBAYAR -> BadgeActiveBg to BadgeActiveText

        AppConstants.StatusBadge.NONAKTIF,
        AppConstants.StatusBadge.IZIN,
        AppConstants.StatusBadge.SAKIT,
        AppConstants.StatusBadge.BELUM_DIBAYAR -> BadgeInactiveBg to BadgeInactiveText

        AppConstants.StatusBadge.ALPA -> BadgeDangerBg to BadgeDangerText
        else -> BadgeInfoBg to BadgeInfoText
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(Dimens.RadiusSm))
            .background(bg)
            .padding(horizontal = Dimens.Space10, vertical = Dimens.SpaceXs)
    ) {
        Text(
            text = status,
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Warning, contentDescription = null, tint = ErrorRed) },
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
            ) {
                Text(stringResource(R.string.action_hapus))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth().padding(Dimens.SpaceXl),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun EmptyStateView(message: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth().padding(Dimens.SpaceXl),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ErrorBanner(message: UiText?, modifier: Modifier = Modifier) {
    if (message == null) return
    val text = message.asString()
    if (text.isBlank()) return
    Card(
        colors = CardDefaults.cardColors(containerColor = BadgeDangerBg),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            color = BadgeDangerText,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(Dimens.Space12)
        )
    }
}

@Composable
fun SuccessBanner(message: UiText?, modifier: Modifier = Modifier) {
    if (message == null) return
    val text = message.asString()
    if (text.isBlank()) return
    Surface(
        color = BadgeActiveBg,
        shape = RoundedCornerShape(Dimens.RadiusField),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            color = BadgeActiveText,
            fontSize = Dimens.TextSm,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(Dimens.Space10)
        )
    }
}
