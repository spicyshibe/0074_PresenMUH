package com.example.presenmuh.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.presenmuh.R
import com.example.presenmuh.ui.theme.Dimens

/**
 * Explicit PDF vs CSV export format selection dialog per FR-50 and Pedoman D.9.
 */
@Composable
fun ExportFormatDialog(
    title: String,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space10)) {
                Text(stringResource(R.string.dialog_export_desc))
                Button(
                    onClick = {
                        onDismiss()
                        onExportPdf()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Description, contentDescription = null)
                    Spacer(Modifier.width(Dimens.SpaceMd))
                    Text(stringResource(R.string.btn_export_pdf))
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onExportCsv()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.TableChart, contentDescription = null)
                    Spacer(Modifier.width(Dimens.SpaceMd))
                    Text(stringResource(R.string.btn_export_csv))
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close))
            }
        }
    )
}
