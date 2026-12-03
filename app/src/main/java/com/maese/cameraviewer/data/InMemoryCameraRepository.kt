package com.maese.cameraviewer.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Keeps the cameras **in memory only**.
 *
 * ⚠️ The cameras are lost when the app is closed. Saving them to disk is US-05
 * ("Save the configuration"); that story will replace this class with a persistent
 * implementation of [CameraRepository].
 */
class InMemoryCameraRepository(initial: List<Camera> = emptyList()) : CameraRepository {

    private val cameras = MutableStateFlow(initial)

    override fun getAll(): Flow<List<Camera>> = cameras.asStateFlow()

    override suspend fun get(id: String): Camera? = cameras.value.firstOrNull { it.id == id }

    override suspend fun add(camera: Camera) {
        cameras.update { current ->
            require(current.none { it.id == camera.id }) { "Duplicate camera id" }
            current + camera
        }
    }

    override suspend fun update(camera: Camera) {
        cameras.update { current -> current.map { if (it.id == camera.id) camera else it } }
    }

    override suspend fun delete(id: String) {
        cameras.update { current -> current.filterNot { it.id == id } }
    }
}
