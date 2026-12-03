package com.maese.cameraviewer

import com.maese.cameraviewer.data.CameraRepository
import com.maese.cameraviewer.data.InMemoryCameraRepository
import com.maese.cameraviewer.data.connection.CameraConnectionTester
import com.maese.cameraviewer.data.connection.FakeCameraConnectionTester

/**
 * Simple manual dependency injection: one instance per app, created in [CameraViewerApplication].
 * Tests build their own container with fakes.
 */
class AppContainer(
    val cameraRepository: CameraRepository = InMemoryCameraRepository(),
    // TEMPORARY: fake tester until the real ONVIF client arrives (second part of US-01).
    val connectionTester: CameraConnectionTester = FakeCameraConnectionTester(),
)
