package com.vsf.app.domain.repository

import com.vsf.app.common.ApiResult
import com.vsf.app.domain.entity.Media
import com.vsf.app.domain.entity.MediaResponse
import kotlinx.coroutines.flow.Flow

interface MediaRepository {
    fun uploadFile(
        params: Media
    ): Flow<ApiResult<MediaResponse>>
}
