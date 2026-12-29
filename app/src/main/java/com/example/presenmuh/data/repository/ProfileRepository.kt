package com.example.presenmuh.data.repository

import com.example.presenmuh.R
import com.example.presenmuh.data.local.AppConstants
import com.example.presenmuh.data.local.ContentUriHelper
import com.example.presenmuh.data.local.PickedFilePayload
import com.example.presenmuh.data.local.SessionManager
import com.example.presenmuh.data.model.UserDto
import com.example.presenmuh.data.network.ApiService
import com.example.presenmuh.ui.common.UiText
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

class ProfileRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {
    private val gson = Gson()
    private val textMedia = AppConstants.Network.CONTENT_TYPE_TEXT_PLAIN.toMediaType()

    suspend fun getProfile(): ApiResult<UserDto> {
        val result = safeApiCall {
            apiService.getProfile().data
                ?: throw UiTextException(UiText.StringResource(R.string.err_profile_not_found))
        }
        if (result is ApiResult.Success) {
            sessionManager.updateUserSnapshot(result.data)
        }
        return result
    }

    suspend fun updateProfile(
        nama: String,
        telegramId: String,
        password: String,
        photo: PickedFilePayload?,
        dynamicFields: Map<String, String>?
    ): ApiResult<UserDto> {
        val result = safeApiCall {
            val part = photo?.let { ContentUriHelper.toMultipartPart(AppConstants.Params.PART_FOTO, it) }
            val resp = apiService.updateProfile(
                foto = part,
                nama = nama.trim().toRequestBody(textMedia),
                telegramId = telegramId.trim().toRequestBody(textMedia),
                password = if (password.isNotBlank()) password.toRequestBody(textMedia) else null,
                dynamicFields = dynamicFields?.let { gson.toJson(it).toRequestBody(textMedia) }
            )
            resp.data ?: throw UiTextException(
                resp.message?.takeIf { it.isNotBlank() }?.let(UiText::DynamicString)
                    ?: UiText.StringResource(R.string.err_profile_update)
            )
        }
        if (result is ApiResult.Success) {
            sessionManager.updateUserSnapshot(result.data)
        }
        return result
    }
}
