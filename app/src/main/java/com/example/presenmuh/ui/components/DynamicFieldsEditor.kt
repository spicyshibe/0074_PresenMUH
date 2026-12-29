package com.example.presenmuh.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.ui.theme.Dimens

/**
 * Editable key/value dynamic fields widget enforcing DR-05 (max 5 pairs per entity).
 */
@Composable
fun DynamicFieldsEditor(
    fields: List<Pair<String, String>>,
    onFieldsChange: (List<Pair<String, String>>) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Dimens.SpaceMd)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(
                    R.string.label_dynamic_fields_fmt,
                    fields.size,
                    AppConstants.Bounds.MAX_DYNAMIC_FIELDS
                ),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            if (fields.size < AppConstants.Bounds.MAX_DYNAMIC_FIELDS) {
                TextButton(
                    onClick = { onFieldsChange(fields + ("" to "")) }
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(Dimens.IconMd))
                    Spacer(Modifier.width(Dimens.SpaceXs))
                    Text(stringResource(R.string.btn_add_field))
                }
            }
        }

        fields.forEachIndexed { index, pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceMd),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = pair.first,
                    onValueChange = { newKey ->
                        val updated = fields.toMutableList()
                        updated[index] = newKey to pair.second
                        onFieldsChange(updated)
                    },
                    label = { Text(stringResource(R.string.label_attr_key)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = pair.second,
                    onValueChange = { newVal ->
                        val updated = fields.toMutableList()
                        updated[index] = pair.first to newVal
                        onFieldsChange(updated)
                    },
                    label = { Text(stringResource(R.string.label_attr_value)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        val updated = fields.toMutableList()
                        updated.removeAt(index)
                        onFieldsChange(updated)
                    }
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.cd_delete_field))
                }
            }
        }
    }
}

fun List<Pair<String, String>>.toDynamicFieldsMap(): Map<String, String>? {
    val map = this.mapNotNull { (k, v) ->
        val cleanK = k.trim()
        if (cleanK.isEmpty()) null else cleanK to v.trim()
    }.toMap()
    return if (map.isEmpty()) null else map
}
