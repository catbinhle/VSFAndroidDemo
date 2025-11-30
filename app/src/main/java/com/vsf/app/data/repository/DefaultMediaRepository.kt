package com.vsf.app.data.repository

import com.vsf.app.common.ApiResult
import com.vsf.app.data.network.NetworkClient
import com.vsf.app.domain.entity.Media
import com.vsf.app.domain.entity.MediaResponse
import com.vsf.app.domain.repository.MediaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class DefaultMediaRepository(
    private val networkClient: NetworkClient
) : MediaRepository {

    override fun uploadFile(params: Media): Flow<ApiResult<MediaResponse>> = flow {
        emit(ApiResult.Loading)
        val result = networkClient.uploadMedia(params)
        emit(
            result.fold(
                onSuccess = { ApiResult.Success(it) },
                onFailure = { ApiResult.Error(it) }
            )
        )
    }
}
