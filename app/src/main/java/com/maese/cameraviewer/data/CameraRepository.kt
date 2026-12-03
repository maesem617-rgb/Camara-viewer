package com.maese.cameraviewer.data

import kotlinx.coroutines.flow.Flow

/** Source of truth for the cameras the user has added. */
interface CameraRepository {

    /** All cameras, in the order they were added. Emits again on every change. */
    fun getAll(): Flow<List<Camera>>

    /** The camera with [id], or `null` if it does not exist. */
    suspend fun get(id: String): Camera?

    /** Adds [camera]. Its [Camera.id] must be unique. */
    suspend fun add(camera: Camera)

    /** Replaces the camera that has the same [Camera.id]. Does nothing if it does not exist. */
    suspend fun update(camera: Camera)

    /** Deletes the camera with [id]. Does nothing if it does not exist. */
    suspend fun delete(id: String)
}
