package com.example.presenmuh.data.local

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.presenmuh.R
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

data class PickedFilePayload(
    val fileName: String,
    val mimeType: String,
    val bytes: ByteArray
)

object ContentUriHelper {

    fun readUriBytes(context: Context, uri: Uri, fallbackName: String, defaultMime: String): Result<PickedFilePayload> {
        return runCatching {
            val resolver = context.contentResolver
            var displayName = fallbackName
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        cursor.getString(idx)?.takeIf { it.isNotBlank() }?.let { displayName = it }
                    }
                }
            }
            val mime = resolver.getType(uri) ?: defaultMime
            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IllegalStateException(context.getString(R.string.err_read_selected_file))
            PickedFilePayload(fileName = displayName, mimeType = mime, bytes = bytes)
        }
    }

    fun toMultipartPart(partName: String, payload: PickedFilePayload): MultipartBody.Part {
        val body = payload.bytes.toRequestBody(payload.mimeType.toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(partName, payload.fileName, body)
    }
}
