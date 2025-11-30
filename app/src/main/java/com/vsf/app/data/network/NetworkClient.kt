package com.vsf.app.data.network

import com.vsf.app.domain.entity.Media
import com.vsf.app.domain.entity.MediaResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import java.io.IOException
import java.util.UUID
import java.util.concurrent.TimeUnit

class NetworkClient(
    private val config: NetworkConfig
) {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .callTimeout(config.timeoutSeconds, TimeUnit.SECONDS)
        .connectTimeout(config.timeoutSeconds, TimeUnit.SECONDS)
        .readTimeout(config.timeoutSeconds, TimeUnit.SECONDS)
        .writeTimeout(config.timeoutSeconds, TimeUnit.SECONDS)
        .build()

    suspend fun uploadMedia(media: Media): Result<MediaResponse> = withContext(Dispatchers.IO) {
        val data = media.data ?: return@withContext Result.failure(IllegalArgumentException("File data is empty"))
        val contentType = (media.mimeType ?: "application/octet-stream").toMediaTypeOrNull()
        val body = RequestBody.create(contentType, data)
        val multipartBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", media.fileName, body)
            .build()

        val requestBuilder = Request.Builder()
            .url(config.buildUrl(ApiEndpoints.uploadMedia()))
            .post(multipartBody)

        config.defaultHeaders.forEach { (key, value) ->
            requestBuilder.addHeader(key, value)
        }

        val response = runCatching { client.newCall(requestBuilder.build()).execute() }
        if (response.isFailure) {
            return@withContext Result.failure(response.exceptionOrNull() ?: IOException("Unknown error"))
        }

        response.getOrThrow().use { resp ->
            return@withContext if (resp.isSuccessful) {
                val bytes = resp.body?.bytes()
                Result.success(
                    MediaResponse(
                        requestId = UUID.randomUUID().toString(),
                        data = bytes
                    )
                )
            } else {
                Result.failure(IOException("HTTP ${resp.code} ${resp.message}"))
            }
        }
    }
}
