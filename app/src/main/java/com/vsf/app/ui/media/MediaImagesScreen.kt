package com.vsf.app.ui.media

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.vsf.app.domain.usecase.MediaUseCase

@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun MediaImagesScreen(
    navController: NavController,
    mediaUseCase: MediaUseCase
) {
    val context = LocalContext.current
    val viewModel = remember { MediaImagesViewModel(mediaUseCase, context.contentResolver) }
    var showPreview by remember { mutableStateOf(false) }
    var imageInfo by remember { mutableStateOf<ImageInfo?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(viewModel.uiState.maxSelection)
    ) { uris ->
        viewModel.onImagesSelected(uris)
    }

    // For Android 13+ permission to read media
    val photoPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
        }
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            photoPermissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
        }
    }

    val uiState = viewModel.uiState

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Media Images") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Selected: ${uiState.selectedUris.size}")
                if (uiState.isUploading) {
                    CircularProgressIndicator(modifier = Modifier.height(24.dp))
                }
            }

            Button(
                onClick = {
                    viewModel.chooseImage(3)
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            ) {
                Text(text = "Choose Image")
            }

            Button(onClick = {
                imageInfo = viewModel.getImageInfo(uiState.currentIndex)
            }) {
                Text(text = "Get Image Info")
            }

            Button(onClick = {
                if (uiState.bitmaps.isNotEmpty()) showPreview = true
            }) {
                Text(text = "Preview Image")
            }

            Button(onClick = { viewModel.saveImage(uiState.currentIndex) }) {
                Text(text = "Save Image")
            }

            Button(onClick = { viewModel.uploadImage(uiState.currentIndex) }) {
                Text(text = "Upload Image")
            }

            Button(onClick = { navController.popBackStack() }) {
                Text(text = "Back")
            }

            uiState.message?.let {
                Text(text = it, color = Color(0xFF0B8043))
            }
            uiState.error?.let {
                Text(text = it, color = Color(0xFFB00020))
            }

            imageInfo?.let { info ->
                ImageInfoCard(info = info)
            }

            if (uiState.bitmaps.isNotEmpty()) {
                Text(text = "Preview Thumbnails:")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(uiState.bitmaps) { index, bitmap ->
                        androidx.compose.material3.Surface(
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Image $index",
                                modifier = Modifier
                                    .height(140.dp)
                                    .padding(4.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPreview) {
        PreviewImagesDialog(
            bitmaps = uiState.bitmaps,
            onDismiss = { showPreview = false }
        )
    }
}

@Composable
private fun ImageInfoCard(info: ImageInfo) {
    androidx.compose.material3.Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = "Width: ${info.width}")
            Text(text = "Height: ${info.height}")
            Text(text = "Mime: ${info.mimeType ?: "Unknown"}")
            Text(text = "Size: ${info.sizeKb ?: 0} KB")
        }
    }
}
