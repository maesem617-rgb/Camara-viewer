package com.maese.cameraviewer.ui.mosaic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maese.cameraviewer.data.Camera
import com.maese.cameraviewer.data.CameraRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class MosaicUiState(
    val isLoading: Boolean = true,
    val cameras: List<Camera> = emptyList(),
)

class MosaicViewModel(repository: CameraRepository) : ViewModel() {

    val uiState: StateFlow<MosaicUiState> = repository.getAll()
        .map { MosaicUiState(isLoading = false, cameras = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MosaicUiState())
}
