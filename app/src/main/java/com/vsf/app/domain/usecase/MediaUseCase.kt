package com.vsf.app.domain.usecase

import com.vsf.app.common.ApiResult
import com.vsf.app.domain.entity.Media
import com.vsf.app.domain.entity.MediaResponse
import com.vsf.app.domain.repository.MediaRepository
import kotlinx.coroutines.flow.Flow

interface MediaUseCase {
    operator fun invoke(params: Media): Flow<ApiResult<MediaResponse>>
}

class DefaultMediaUseCase(
    private val mediaRepository: MediaRepository
) : MediaUseCase {
    override fun invoke(params: Media): Flow<ApiResult<MediaResponse>> {
        return mediaRepository.uploadFile(params)
    }
}
