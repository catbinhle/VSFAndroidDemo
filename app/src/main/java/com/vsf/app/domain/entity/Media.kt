package com.vsf.app.domain.entity

import android.net.Uri

data class Media(
    val fileName: String,
    val fileExtension: String? = null,
    val fileSize: Long? = null,
    val mimeType: String? = null,
    val data: ByteArray? = null,
    val localUri: Uri? = null
)

data class MediaResponse(
    val requestId: String,
    val data: ByteArray? = null
)
