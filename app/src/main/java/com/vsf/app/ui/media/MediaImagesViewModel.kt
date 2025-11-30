package com.vsf.app.ui.media

import android.content.ContentResolver
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vsf.app.common.ApiResult
import com.vsf.app.domain.entity.Media
import com.vsf.app.domain.usecase.MediaUseCase
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MediaImagesState(
    val selectedUris: List<Uri> = emptyList(),
    val bitmaps: List<Bitmap> = emptyList(),
    val isUploading: Boolean = false,
    val message: String? = null,
    val error: String? = null,
    val includeBase64: Boolean = false,
    val maxSelection: Int = 3,
    val currentIndex: Int = 0
)

data class ImageInfo(
    val width: Int,
    val height: Int,
    val mimeType: String?,
    val sizeKb: Long?
)

class MediaImagesViewModel(
    private val mediaUseCase: MediaUseCase,
    private val contentResolver: ContentResolver
) : ViewModel() {

    var uiState by mutableStateOf(MediaImagesState())
        private set

    fun updateIncludeBase64(include: Boolean) {
        uiState = uiState.copy(includeBase64 = include)
    }

    fun chooseImage(count: Int?) {
        uiState = uiState.copy(maxSelection = count ?: uiState.maxSelection)
    }

    fun onImagesSelected(uris: List<Uri>) {
        viewModelScope.launch {
            val bitmaps = loadBitmaps(uris)
            uiState = uiState.copy(
                selectedUris = uris,
                bitmaps = bitmaps,
                message = null,
                error = null,
                currentIndex = 0
            )
        }
    }

    fun uploadImage(index: Int = 0) {
        val uri = uiState.selectedUris.getOrNull(index) ?: run {
            uiState = uiState.copy(error = "Please choose an image first")
            return
        }

        viewModelScope.launch {
            val bytes = withContext(Dispatchers.IO) { readBytes(uri) }
            if (bytes == null) {
                uiState = uiState.copy(error = "Could not read image data")
                return@launch
            }

            val media = Media(
                fileName = resolveFileName(uri) ?: "media_${System.currentTimeMillis()}",
                fileExtension = resolveExtension(uri),
                fileSize = bytes.size.toLong(),
                mimeType = contentResolver.getType(uri),
                data = bytes,
                localUri = uri
            )

            mediaUseCase(media)
                .onEach { result ->
                    when (result) {
                        is ApiResult.Loading -> uiState = uiState.copy(isUploading = true, message = null, error = null)
                        is ApiResult.Success -> uiState = uiState.copy(isUploading = false, message = "Upload success", error = null)
                        is ApiResult.Error -> uiState = uiState.copy(isUploading = false, error = result.throwable.message)
                    }
                }
                .launchIn(viewModelScope)
        }
    }

    fun compressImage(index: Int = 0, compressLevel: Int = 80) {
        val bitmap = uiState.bitmaps.getOrNull(index) ?: run {
            uiState = uiState.copy(error = "No image to compress")
            return
        }
        viewModelScope.launch {
            val quality = compressLevel.coerceIn(1, 100)
            val compressed = withContext(Dispatchers.Default) {
                ByteArrayOutputStream().use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
                    stream.toByteArray()
                }
            }
            val sizeKb = compressed.size / 1024
            uiState = uiState.copy(message = "Compressed to ~$sizeKb KB")
        }
    }

    fun getImageInfo(index: Int = 0): ImageInfo? {
        val bitmap = uiState.bitmaps.getOrNull(index) ?: return null
        val uri = uiState.selectedUris.getOrNull(index)
        val sizeKb = uri?.let { querySize(it) }
        val mime = uri?.let { contentResolver.getType(it) }
        return ImageInfo(
            width = bitmap.width,
            height = bitmap.height,
            mimeType = mime,
            sizeKb = sizeKb
        )
    }

    fun saveImage(index: Int = 0) {
        val bitmap = uiState.bitmaps.getOrNull(index) ?: run {
            uiState = uiState.copy(error = "No image to save")
            return
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val filename = "vsf_${System.currentTimeMillis()}.jpg"
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                        put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Vsf")
                    }
                    val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: throw IOException("Cannot create MediaStore record")
                    contentResolver.openOutputStream(uri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
                    } ?: throw IOException("Cannot open output stream")
                }
            }
            uiState = result.fold(
                onSuccess = { uiState.copy(message = "Saved to gallery") },
                onFailure = { uiState.copy(error = it.message ?: "Save failed") }
            )
        }
    }

    private suspend fun loadBitmaps(uris: List<Uri>): List<Bitmap> = withContext(Dispatchers.IO) {
        uris.mapNotNull { uri ->
            runCatching {
                contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }.getOrNull()
        }
    }

    private fun readBytes(uri: Uri): ByteArray? {
        return runCatching {
            contentResolver.openInputStream(uri)?.use { it.readBytes() }
        }.getOrNull()
    }

    private fun querySize(uri: Uri): Long? {
        val projection = arrayOf(MediaStore.Images.Media.SIZE)
        contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            val sizeIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
            if (cursor.moveToFirst()) {
                return cursor.getLong(sizeIndex) / 1024
            }
        }
        return null
    }

    private fun resolveFileName(uri: Uri): String? {
        val projection = arrayOf(MediaStore.Images.Media.DISPLAY_NAME)
        contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            if (cursor.moveToFirst()) {
                return cursor.getString(nameIndex)
            }
        }
        return null
    }

    private fun resolveExtension(uri: Uri): String? {
        val name = resolveFileName(uri) ?: return null
        val dotIndex = name.lastIndexOf('.')
        return if (dotIndex != -1 && dotIndex < name.length - 1) {
            name.substring(dotIndex + 1).lowercase(Locale.getDefault())
        } else {
            null
        }
    }
}
