package com.vsf.app.di

import com.vsf.app.data.network.NetworkClient
import com.vsf.app.data.network.NetworkConfig
import com.vsf.app.data.repository.DefaultMediaRepository
import com.vsf.app.domain.repository.MediaRepository
import com.vsf.app.domain.usecase.DefaultMediaUseCase
import com.vsf.app.domain.usecase.MediaUseCase

object AppModule {
    // Change baseUrl to your backend endpoint
    private const val BASE_URL = "https://example.com/api/"

    fun provideNetworkClient(): NetworkClient {
        return NetworkClient(
            NetworkConfig(
                baseUrl = BASE_URL,
                defaultHeaders = emptyMap()
            )
        )
    }

    fun provideMediaRepository(): MediaRepository = DefaultMediaRepository(provideNetworkClient())

    fun provideMediaUseCase(): MediaUseCase = DefaultMediaUseCase(provideMediaRepository())
}
