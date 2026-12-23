package com.example.presenmuh.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.presenmuh.data.model.GeneratedCredentialDto
import com.example.presenmuh.ui.theme.*
import androidx.compose.foundation.text.KeyboardOptions

@Composable
fun FigmaScreenHeader(
    title: String,
    canNavigateBack: Boolean = false,
    onNavigateBack: () -> Unit = {},
    trailing: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (canNavigateBack) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = PurpleInk
                )
            }
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = title,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            color = PurpleInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = trailing
        )
    }
}

@Composable
fun FigmaLogoutPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = DangerRedBg,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = "Log Out",
                tint = DangerRed,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Log Out",
                color = DangerRed,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun CompactSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = "Cari...",
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder, fontSize = 13.sp, color = MutedText) },
        leadingIcon = {
            Icon(Icons.Filled.Search, contentDescription = "Cari", tint = PurplePrimary, modifier = Modifier.size(20.dp))
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = "Bersihkan", tint = MutedText, modifier = Modifier.size(18.dp))
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PurplePrimary,
            unfocusedBorderColor = LavenderBorder,
            focusedContainerColor = WhiteBg,
            unfocusedContainerColor = WhiteBg
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun FigmaTableActionGroup(
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDetails: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ActionMiniButton(
            label = "Edit",
            icon = Icons.Filled.Edit,
            bg = LavenderSurface,
            fg = PurplePrimary,
            onClick = onEdit
        )
        ActionMiniButton(
            label = "Delete",
            icon = Icons.Filled.DeleteOutline,
            bg = DangerRedBg,
            fg = DangerRed,
            onClick = onDelete
        )
        ActionMiniButton(
            label = "Details",
            icon = Icons.Filled.Visibility,
            bg = LavenderSurface,
            fg = PurplePrimary,
            onClick = onDetails
        )
    }
}

@Composable
private fun ActionMiniButton(
    label: String,
    icon: ImageVector,
    bg: Color,
    fg: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = bg,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(14.dp))
            Spacer(Modifier.height(1.dp))
            Text(label, color = fg, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
fun FigmaDetailCard(
    rows: List<Pair<String, String>>,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = WhiteBg,
        border = BorderStroke(1.dp, LavenderBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            rows.forEachIndexed { idx, (label, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = label,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = PurpleInk,
                        modifier = Modifier.weight(0.42f)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = value.ifBlank { "—" },
                        fontSize = 14.sp,
                        color = MutedText,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.58f)
                    )
                }
                if (idx < rows.lastIndex) {
                    HorizontalDivider(color = SubtleDivider, thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
fun FigmaLabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    readOnly: Boolean = false,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    trailingIcon: @Composable (() -> Unit)? = null,
    onClickReadOnly: (() -> Unit)? = null
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = PurpleInk,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Box {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(placeholder, fontSize = 13.sp, color = MutedText) },
                singleLine = singleLine,
                minLines = minLines,
                readOnly = readOnly,
                visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (isPassword) KeyboardType.Password else keyboardType
                ),
                trailingIcon = trailingIcon ?: if (isPassword) {
                    {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = "Toggle password",
                                tint = MutedText
                            )
                        }
                    }
                } else null,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PurplePrimary,
                    unfocusedBorderColor = LavenderBorder,
                    focusedContainerColor = WhiteBg,
                    unfocusedContainerColor = WhiteBg
                ),
                modifier = Modifier.fillMaxWidth()
            )
            if (readOnly && onClickReadOnly != null) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(onClick = onClickReadOnly)
                )
            }
        }
    }
}

@Composable
fun FigmaPrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    containerColor: Color = PurplePrimary,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = WhiteBg
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
        modifier = modifier
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = WhiteBg,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp)
            )
        } else {
            Text(text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun FigmaConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    isDestructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WhiteBg,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PurpleInk)
        },
        text = {
            Text(message, fontSize = 14.sp, color = MutedText)
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) DangerRed else PurplePrimary,
                    contentColor = WhiteBg
                )
            ) {
                Text(confirmText, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, LavenderBorder)
            ) {
                Text("Batal", color = PurplePrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
fun FigmaCsvUploadDialog(
    fieldLabel: String,
    selectedFileName: String?,
    isLoading: Boolean,
    onPickFile: () -> Unit,
    onUpload: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WhiteBg,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text("Upload CSV", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = PurpleInk)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(fieldLabel, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = PurpleInk)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, LavenderBorder),
                        color = WhiteBg,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = selectedFileName ?: "Pilih file CSV...",
                            fontSize = 12.sp,
                            color = if (selectedFileName != null) PurpleInk else MutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        )
                    }
                    Surface(
                        onClick = onPickFile,
                        color = LavenderSurface,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(16.dp))
                            Text("Cari", color = PurplePrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onUpload,
                enabled = !selectedFileName.isNullOrBlank() && !isLoading,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text(if (isLoading) "Mengunggah..." else "Upload", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, LavenderBorder)
            ) {
                Text("Batal", color = PurplePrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
fun FigmaOneTimeCredentialsDialog(
    credentials: List<GeneratedCredentialDto>,
    onDismiss: () -> Unit
) {
    if (credentials.isEmpty()) return
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WhiteBg,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text("Kredensial Akun Baru", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PurpleInk)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Simpan dan bagikan username serta kata sandi bawaan berikut kepada pemilik akun (hanya ditampilkan sekali):",
                    fontSize = 12.sp,
                    color = MutedText
                )
                credentials.forEach { c ->
                    Surface(
                        color = LavenderLight,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, LavenderBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("${c.nama} (${c.status})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PurpleInk)
                            Text("Username: ${c.username}", fontSize = 12.sp, color = PurpleHeaderInk)
                            Text("Password: ${c.temporaryPassword}", fontSize = 12.sp, color = PurpleHeaderInk)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text("OK", fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
fun CollapsibleDynamicFieldsSection(
    fields: List<Pair<String, String>>,
    onFieldsChange: (List<Pair<String, String>>) -> Unit
) {
    var expanded by remember { mutableStateOf(fields.isNotEmpty()) }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = LavenderLight,
        border = BorderStroke(1.dp, LavenderBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Atribut Tambahan Opsional (${fields.size}/5)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PurpleHeaderInk
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "Toggle atribut tambahan",
                    tint = PurpleHeaderInk
                )
            }
            if (expanded) {
                Spacer(Modifier.height(8.dp))
                DynamicFieldsEditor(fields = fields, onFieldsChange = onFieldsChange)
            }
        }
    }
}

@Composable
fun ProfileAvatarCircle(
    fotoUrl: String?,
    previewBytes: ByteArray? = null,
    size: Dp = 112.dp
) {
    val decodedBytes = remember(fotoUrl, previewBytes) {
        when {
            previewBytes != null -> previewBytes
            !fotoUrl.isNullOrBlank() && fotoUrl.startsWith("data:image") -> {
                runCatching {
                    val b64 = fotoUrl.substringAfter("base64,", "")
                    if (b64.isNotBlank()) Base64.decode(b64, Base64.DEFAULT) else null
                }.getOrNull()
            }
            else -> null
        }
    }

    val bitmap = remember(decodedBytes) {
        decodedBytes?.let { runCatching { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }.getOrNull() }
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(LavenderSurface)
            .border(1.5.dp, LavenderBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        when {
            bitmap != null -> {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Foto profil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            !fotoUrl.isNullOrBlank() && !fotoUrl.startsWith("data:") -> {
                AsyncImage(
                    model = fotoUrl,
                    contentDescription = "Foto profil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Text(
                    text = "Foto profil",
                    fontSize = 13.sp,
                    color = MutedText,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

enum class AsdosNavTab(val label: String, val icon: ImageVector) {
    ATTENDANCE("Attendance", Icons.Filled.DateRange),
    DASHBOARD("Dashboard", Icons.Filled.GridView),
    PROFILE("Profile", Icons.Filled.PersonOutline)
}

@Composable
fun AsdosBottomNav(
    selectedTab: AsdosNavTab,
    onSelect: (AsdosNavTab) -> Unit
) {
    Surface(
        color = WhiteBg,
        shadowElevation = 6.dp
    ) {
        Column {
            HorizontalDivider(color = SubtleDivider, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(vertical = 8.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AsdosNavTab.entries.forEach { tab ->
                    BottomNavItemView(
                        label = tab.label,
                        icon = tab.icon,
                        selected = tab == selectedTab,
                        onClick = { onSelect(tab) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

enum class AdminNavTab(val label: String, val icon: ImageVector) {
    PRESENSI("Presensi", Icons.Filled.DateRange),
    JADWAL("Jadwal", Icons.Filled.Schedule),
    DASHBOARD("Dashboard", Icons.Filled.GridView),
    PENGGUNA("Pengguna", Icons.Filled.PersonOutline),
    MATAKULIAH("Matakuliah", Icons.Filled.Book)
}

@Composable
fun AdminBottomNav(
    selectedTab: AdminNavTab,
    onSelect: (AdminNavTab) -> Unit
) {
    Surface(
        color = WhiteBg,
        shadowElevation = 6.dp
    ) {
        Column {
            HorizontalDivider(color = SubtleDivider, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AdminNavTab.entries.forEach { tab ->
                    BottomNavItemView(
                        label = tab.label,
                        icon = tab.icon,
                        selected = tab == selectedTab,
                        onClick = { onSelect(tab) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavItemView(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (selected) LavenderSurface else Color.Transparent)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) PurplePrimary else MutedText,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) PurpleInk else MutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
