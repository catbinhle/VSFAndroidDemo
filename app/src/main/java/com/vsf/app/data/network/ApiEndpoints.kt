package com.vsf.app.data.network

object ApiEndpoints {
    private const val UploadPath = "media/upload"
    fun uploadMedia(path: String = UploadPath): String = path
}
