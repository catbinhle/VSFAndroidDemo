package com.vsf.app.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vsf.app.common.ApiResult
import com.vsf.app.domain.entity.Media
import com.vsf.app.domain.usecase.MediaUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val mediaUseCase: MediaUseCase
) : ViewModel() {

    private val _events = MutableSharedFlow<ApiResult<Any>>()
    val events: SharedFlow<ApiResult<Any>> = _events

    fun uploadFile(media: Media) {
        viewModelScope.launch {
            mediaUseCase(media).collect { result ->
                @Suppress("UNCHECKED_CAST")
                _events.emit(result as ApiResult<Any>)
            }
        }
    }

    fun request(
        url: String,
        headers: Map<String, String>,
        method: String,
        data: Map<String, String>,
        timeout: Int,
        dataType: String,
        includeHeader: Boolean
    ) {
        // Implement generic request handling if needed
    }

    fun downloadFile(url: String, headers: Map<String, String>) {
        // Implement download logic when backend is defined
    }
}
