package com.example.presenmuh.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import coil.compose.AsyncImage
import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.ValidationHelpers
import com.example.presenmuh.data.model.GeneratedCredentialDto
import com.example.presenmuh.ui.theme.*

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
            .padding(top = Dimens.SpaceMd, bottom = Dimens.Space12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (canNavigateBack) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.size(Dimens.SizeBackBtn)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = PurpleInk
                )
            }
            Spacer(Modifier.width(Dimens.SpaceXs))
        }
        Text(
            text = title,
            fontSize = Dimens.TextHeader,
            fontWeight = FontWeight.Bold,
            color = PurpleInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMd),
            content = trailing
        )
    }
}

@Composable
fun FigmaLogoutPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val logoutLabel = stringResource(R.string.action_logout)
    Surface(
        onClick = onClick,
        color = DangerRedBg,
        shape = RoundedCornerShape(Dimens.RadiusPill),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Dimens.Space14, vertical = Dimens.SpaceMd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceSm)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = logoutLabel,
                tint = DangerRed,
                modifier = Modifier.size(Dimens.IconSm)
            )
            Text(
                text = logoutLabel,
                color = DangerRed,
                fontSize = Dimens.TextMd,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun CompactSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String? = null,
    modifier: Modifier = Modifier
) {
    val effectivePlaceholder = placeholder ?: stringResource(R.string.search_placeholder_default)
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(effectivePlaceholder, fontSize = Dimens.TextMd, color = MutedText) },
        leadingIcon = {
            Icon(
                Icons.Filled.Search,
                contentDescription = stringResource(R.string.action_search),
                tint = PurplePrimary,
                modifier = Modifier.size(Dimens.IconLg)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_clear),
                        tint = MutedText,
                        modifier = Modifier.size(Dimens.IconMd)
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(Dimens.RadiusCard),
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
        horizontalArrangement = Arrangement.spacedBy(Dimens.Space5),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ActionMiniButton(
            label = stringResource(R.string.action_edit),
            icon = Icons.Filled.Edit,
            bg = LavenderSurface,
            fg = PurplePrimary,
            onClick = onEdit
        )
        ActionMiniButton(
            label = stringResource(R.string.action_delete),
            icon = Icons.Filled.DeleteOutline,
            bg = DangerRedBg,
            fg = DangerRed,
            onClick = onDelete
        )
        ActionMiniButton(
            label = stringResource(R.string.action_details),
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
        shape = RoundedCornerShape(Dimens.RadiusSm)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Dimens.SpaceSm, vertical = Dimens.Space5),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(Dimens.IconMini))
            Spacer(Modifier.height(Dimens.SpaceXxxs))
            Text(label, color = fg, fontSize = Dimens.TextMicro, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
fun FigmaDetailCard(
    rows: List<Pair<String, String>>,
    modifier: Modifier = Modifier
) {
    val dashEmpty = stringResource(R.string.dash_empty)
    Surface(
        shape = RoundedCornerShape(Dimens.RadiusCard),
        color = WhiteBg,
        border = BorderStroke(Dimens.StrokeHairline, LavenderBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            rows.forEachIndexed { idx, (label, value) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.SpaceLg, vertical = Dimens.Space14),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = label,
                        fontSize = Dimens.TextBase,
                        fontWeight = FontWeight.Medium,
                        color = PurpleInk,
                        modifier = Modifier.weight(0.42f)
                    )
                    Spacer(Modifier.width(Dimens.Space12))
                    Text(
                        text = value.ifBlank { dashEmpty },
                        fontSize = Dimens.TextBase,
                        color = MutedText,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(0.58f)
                    )
                }
                if (idx < rows.lastIndex) {
                    HorizontalDivider(color = SubtleDivider, thickness = Dimens.StrokeHairline)
                }
            }
        }
    }
}

fun Modifier.formImeScroll(
    innerPadding: PaddingValues,
    scrollState: ScrollState
): Modifier = this
    .padding(innerPadding)
    .consumeWindowInsets(innerPadding)
    .imePadding()
    .verticalScroll(scrollState)

/**
 * Formats integer nominal digits cleanly as Indonesian grouped currency ending in `,00`.
 */
class CurrencyVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }
        val formatted = ValidationHelpers.formatTarifWithDecimal(raw)
        val (origToTrans, transToOrig) = ValidationHelpers.computeCurrencyCursorMappings(raw)
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                origToTrans[offset.coerceIn(0, raw.length)]

            override fun transformedToOriginal(offset: Int): Int =
                transToOrig[offset.coerceIn(0, formatted.length)]
        }
        return TransformedText(AnnotatedString(formatted), mapping)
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
    errorText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    onClickReadOnly: (() -> Unit)? = null
) {
    var passwordVisible by remember { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)

    LaunchedEffect(isFocused, imeBottom) {
        if (isFocused && imeBottom > 0) {
            bringIntoViewRequester.bringIntoView()
        }
    }

    val effectiveTransformation = visualTransformation ?: if (isPassword && !passwordVisible) {
        PasswordVisualTransformation()
    } else {
        VisualTransformation.None
    }

    Column(modifier = modifier.fillMaxWidth().bringIntoViewRequester(bringIntoViewRequester)) {
        Text(
            text = label,
            fontSize = Dimens.TextMd,
            fontWeight = FontWeight.SemiBold,
            color = PurpleInk,
            modifier = Modifier.padding(bottom = Dimens.SpaceSm)
        )
        Box {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(placeholder, fontSize = Dimens.TextMd, color = MutedText) },
                singleLine = singleLine,
                minLines = minLines,
                readOnly = readOnly,
                isError = errorText != null,
                supportingText = errorText?.let { err ->
                    { Text(err, fontSize = Dimens.TextXs, color = DangerRed) }
                },
                visualTransformation = effectiveTransformation,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (isPassword) KeyboardType.Password else keyboardType
                ),
                trailingIcon = trailingIcon ?: if (isPassword) {
                    {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = stringResource(R.string.cd_toggle_password),
                                tint = MutedText
                            )
                        }
                    }
                } else null,
                shape = RoundedCornerShape(Dimens.RadiusField),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PurplePrimary,
                    unfocusedBorderColor = LavenderBorder,
                    errorBorderColor = DangerRed,
                    focusedContainerColor = WhiteBg,
                    unfocusedContainerColor = WhiteBg
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused }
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
fun FigmaDeskripsiField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorText: String? = null
) {
    FigmaLabeledField(
        label = stringResource(R.string.label_deskripsi),
        value = value,
        onValueChange = onValueChange,
        placeholder = stringResource(R.string.hint_deskripsi),
        singleLine = false,
        minLines = 3,
        errorText = errorText,
        modifier = modifier
    )
}

@Composable
fun FigmaNumberStepperField(
    label: String,
    value: Int,
    minValue: Int,
    maxValue: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = Dimens.TextMd,
            fontWeight = FontWeight.SemiBold,
            color = PurpleInk,
            modifier = Modifier.padding(bottom = Dimens.SpaceSm)
        )
        Surface(
            shape = RoundedCornerShape(Dimens.RadiusField),
            color = WhiteBg,
            border = BorderStroke(Dimens.StrokeHairline, LavenderBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.Space10, vertical = Dimens.SpaceSm),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = { if (value > minValue) onValueChange(value - 1) },
                    enabled = value > minValue,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = LavenderSurface,
                        contentColor = PurplePrimary
                    ),
                    modifier = Modifier.size(Dimens.SizeStepperBtn)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = stringResource(R.string.cd_decrement_fmt, label)
                    )
                }
                Text(
                    text = value.toString(),
                    fontSize = Dimens.TextSubtitle,
                    fontWeight = FontWeight.Bold,
                    color = PurpleInk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(min = Dimens.WidthStepperValue)
                )
                FilledTonalIconButton(
                    onClick = { if (value < maxValue) onValueChange(value + 1) },
                    enabled = value < maxValue,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = LavenderSurface,
                        contentColor = PurplePrimary
                    ),
                    modifier = Modifier.size(Dimens.SizeStepperBtn)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.cd_increment_fmt, label)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> FigmaDropdownField(
    label: String,
    selectedText: String,
    placeholder: String,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = Dimens.TextMd,
            fontWeight = FontWeight.SemiBold,
            color = PurpleInk,
            modifier = Modifier.padding(bottom = Dimens.SpaceSm)
        )
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedText,
                onValueChange = {},
                readOnly = true,
                placeholder = { Text(placeholder, fontSize = Dimens.TextMd, color = MutedText) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                shape = RoundedCornerShape(Dimens.RadiusField),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PurplePrimary,
                    unfocusedBorderColor = LavenderBorder,
                    focusedContainerColor = WhiteBg,
                    unfocusedContainerColor = WhiteBg
                ),
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = WhiteBg
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(optionLabel(option)) },
                        onClick = {
                            expanded = false
                            onSelect(option)
                        }
                    )
                }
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
    containerColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val effectiveContainerColor = containerColor ?: PurplePrimary
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(Dimens.RadiusPill),
        colors = ButtonDefaults.buttonColors(
            containerColor = effectiveContainerColor,
            contentColor = WhiteBg
        ),
        contentPadding = PaddingValues(horizontal = Dimens.Space24, vertical = Dimens.Space12),
        modifier = modifier
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = WhiteBg,
                strokeWidth = Dimens.StrokeProgress,
                modifier = Modifier.size(Dimens.IconMd)
            )
        } else {
            Text(text, fontSize = Dimens.TextBase, fontWeight = FontWeight.SemiBold)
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
        shape = RoundedCornerShape(Dimens.RadiusDialogLg),
        title = {
            Text(title, fontSize = Dimens.TextDialogTitle, fontWeight = FontWeight.Bold, color = PurpleInk)
        },
        text = {
            Text(message, fontSize = Dimens.TextBase, color = MutedText)
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(Dimens.RadiusPill),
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
                shape = RoundedCornerShape(Dimens.RadiusPill),
                border = BorderStroke(Dimens.StrokeHairline, LavenderBorder)
            ) {
                Text(stringResource(R.string.action_cancel), color = PurplePrimary, fontWeight = FontWeight.SemiBold)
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
        shape = RoundedCornerShape(Dimens.RadiusDialogLg),
        title = {
            Text(
                stringResource(R.string.dialog_upload_csv_title),
                fontSize = Dimens.TextDialogTitleLg,
                fontWeight = FontWeight.Bold,
                color = PurpleInk
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)) {
                Text(fieldLabel, fontSize = Dimens.TextMd, fontWeight = FontWeight.Medium, color = PurpleInk)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
                ) {
                    Surface(
                        shape = RoundedCornerShape(Dimens.RadiusField),
                        border = BorderStroke(Dimens.StrokeHairline, LavenderBorder),
                        color = WhiteBg,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = selectedFileName ?: stringResource(R.string.hint_pick_csv),
                            fontSize = Dimens.TextSm,
                            color = if (selectedFileName != null) PurpleInk else MutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = Dimens.Space12, vertical = Dimens.Space12)
                        )
                    }
                    Surface(
                        onClick = onPickFile,
                        color = LavenderSurface,
                        shape = RoundedCornerShape(Dimens.RadiusField)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = Dimens.Space12, vertical = Dimens.Space10),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceXs)
                        ) {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(Dimens.IconSm))
                            Text(stringResource(R.string.action_search), color = PurplePrimary, fontSize = Dimens.TextMd, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onUpload,
                enabled = !selectedFileName.isNullOrBlank() && !isLoading,
                shape = RoundedCornerShape(Dimens.RadiusPill),
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text(
                    if (isLoading) stringResource(R.string.action_uploading) else stringResource(R.string.action_upload),
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(Dimens.RadiusPill),
                border = BorderStroke(Dimens.StrokeHairline, LavenderBorder)
            ) {
                Text(stringResource(R.string.action_cancel), color = PurplePrimary, fontWeight = FontWeight.SemiBold)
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
        shape = RoundedCornerShape(Dimens.RadiusDialogLg),
        title = {
            Text(
                stringResource(R.string.dialog_one_time_cred_title),
                fontSize = Dimens.TextDialogTitle,
                fontWeight = FontWeight.Bold,
                color = PurpleInk
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = Dimens.DialogMaxHeightMd)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)
            ) {
                Text(
                    stringResource(R.string.dialog_one_time_cred_desc),
                    fontSize = Dimens.TextSm,
                    color = MutedText
                )
                credentials.forEach { c ->
                    Surface(
                        color = LavenderLight,
                        shape = RoundedCornerShape(Dimens.RadiusField),
                        border = BorderStroke(Dimens.StrokeHairline, LavenderBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(Dimens.Space10)) {
                            Text(
                                stringResource(R.string.cred_header_fmt, c.nama, c.status),
                                fontWeight = FontWeight.Bold,
                                fontSize = Dimens.TextMd,
                                color = PurpleInk
                            )
                            Text(
                                stringResource(R.string.cred_username_fmt, c.username),
                                fontSize = Dimens.TextSm,
                                color = PurpleHeaderInk
                            )
                            Text(
                                stringResource(R.string.cred_password_fmt, c.temporaryPassword),
                                fontSize = Dimens.TextSm,
                                color = PurpleHeaderInk
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(Dimens.RadiusPill),
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text(stringResource(R.string.action_ok), fontWeight = FontWeight.SemiBold)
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
        shape = RoundedCornerShape(Dimens.RadiusMd),
        color = LavenderLight,
        border = BorderStroke(Dimens.StrokeHairline, LavenderBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(Dimens.Space12)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        R.string.label_optional_attrs_fmt,
                        fields.size,
                        AppConstants.Bounds.MAX_DYNAMIC_FIELDS
                    ),
                    fontSize = Dimens.TextMd,
                    fontWeight = FontWeight.SemiBold,
                    color = PurpleHeaderInk
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = stringResource(R.string.cd_toggle_optional_attrs),
                    tint = PurpleHeaderInk
                )
            }
            if (expanded) {
                Spacer(Modifier.height(Dimens.SpaceMd))
                DynamicFieldsEditor(fields = fields, onFieldsChange = onFieldsChange)
            }
        }
    }
}

@Composable
fun ProfileAvatarCircle(
    fotoUrl: String?,
    previewBytes: ByteArray? = null,
    size: Dp? = null
) {
    val effectiveSize = size ?: Dimens.SizeAvatarMd
    val decodedBytes = remember(fotoUrl, previewBytes) {
        when {
            previewBytes != null -> previewBytes
            !fotoUrl.isNullOrBlank() && fotoUrl.startsWith(AppConstants.Network.DATA_URI_IMAGE_PREFIX) -> {
                runCatching {
                    val b64 = fotoUrl.substringAfter(AppConstants.Network.DATA_URI_BASE64_MARKER, "")
                    if (b64.isNotBlank()) Base64.decode(b64, Base64.DEFAULT) else null
                }.getOrNull()
            }
            else -> null
        }
    }

    val bitmap = remember(decodedBytes) {
        decodedBytes?.let { runCatching { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }.getOrNull() }
    }

    val photoDesc = stringResource(R.string.cd_profile_photo)
    Box(
        modifier = Modifier
            .size(effectiveSize)
            .clip(CircleShape)
            .background(LavenderSurface)
            .border(Dimens.StrokeMedium, LavenderBorder, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        when {
            bitmap != null -> {
                Image(
                    bitmap = bitmap,
                    contentDescription = photoDesc,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            !fotoUrl.isNullOrBlank() && !fotoUrl.startsWith(AppConstants.Network.DATA_URI_PREFIX) -> {
                AsyncImage(
                    model = fotoUrl,
                    contentDescription = photoDesc,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Text(
                    text = stringResource(R.string.placeholder_photo),
                    fontSize = Dimens.TextMd,
                    color = MutedText,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

enum class AsdosNavTab(@param:StringRes val labelRes: Int, val icon: ImageVector) {
    ATTENDANCE(R.string.tab_attendance, Icons.Filled.DateRange),
    DASHBOARD(R.string.tab_dashboard, Icons.Filled.GridView),
    PROFILE(R.string.tab_profile, Icons.Filled.PersonOutline)
}

@Composable
fun AsdosBottomNav(
    selectedTab: AsdosNavTab,
    onSelect: (AsdosNavTab) -> Unit
) {
    Surface(
        color = WhiteBg,
        shadowElevation = Dimens.ShadowNav
    ) {
        Column {
            HorizontalDivider(color = SubtleDivider, thickness = Dimens.StrokeHairline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(vertical = Dimens.SpaceMd, horizontal = Dimens.SpaceMd),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AsdosNavTab.entries.forEach { tab ->
                    BottomNavItemView(
                        label = stringResource(tab.labelRes),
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

enum class AdminNavTab(@param:StringRes val labelRes: Int, val icon: ImageVector) {
    PRESENSI(R.string.tab_presensi, Icons.Filled.DateRange),
    JADWAL(R.string.tab_jadwal, Icons.Filled.Schedule),
    DASHBOARD(R.string.tab_dashboard, Icons.Filled.GridView),
    PENGGUNA(R.string.tab_pengguna, Icons.Filled.PersonOutline),
    MATAKULIAH(R.string.tab_matakuliah, Icons.Filled.Book)
}

@Composable
fun AdminBottomNav(
    selectedTab: AdminNavTab,
    onSelect: (AdminNavTab) -> Unit
) {
    Surface(
        color = WhiteBg,
        shadowElevation = Dimens.ShadowNav
    ) {
        Column {
            HorizontalDivider(color = SubtleDivider, thickness = Dimens.StrokeHairline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(vertical = Dimens.SpaceMd, horizontal = Dimens.SpaceXs),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AdminNavTab.entries.forEach { tab ->
                    BottomNavItemView(
                        label = stringResource(tab.labelRes),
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
            .clip(RoundedCornerShape(Dimens.RadiusCard))
            .clickable(onClick = onClick)
            .padding(vertical = Dimens.SpaceXxs),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(Dimens.RadiusPill))
                .background(if (selected) LavenderSurface else TransparentColor)
                .padding(horizontal = Dimens.SpaceLg, vertical = Dimens.SpaceXs),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) PurplePrimary else MutedText,
                modifier = Modifier.size(Dimens.IconLg)
            )
        }
        Spacer(Modifier.height(Dimens.SpaceXxs))
        Text(
            text = label,
            fontSize = Dimens.TextXs,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) PurpleInk else MutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
