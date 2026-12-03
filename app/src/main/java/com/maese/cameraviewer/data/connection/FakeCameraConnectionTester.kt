package com.maese.cameraviewer.data.connection

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * ⚠️ TEMPORARY fake: it does not talk to any camera. It will be replaced by the real ONVIF
 * client in the second part of US-01 (#7).
 *
 * Each step takes [stepDelayMillis]. To try the error messages, use an IP that ends in:
 * - `.250` → wrong username or password
 * - `.251` → camera without ONVIF
 * - `.252` → camera not found
 *
 * Any other IP succeeds with example RTSP URLs.
 */
class FakeCameraConnectionTester(
    private val stepDelayMillis: Long = DEFAULT_STEP_DELAY_MILLIS,
) : CameraConnectionTester {

    override fun test(request: ConnectionRequest): Flow<ConnectionProgress> = flow {
        val failure = failureFor(request.ip)
        for (step in ConnectionStep.entries) {
            emit(ConnectionProgress.StepStarted(step))
            delay(stepDelayMillis)
            if (failure != null && failure.first == step) {
                emit(ConnectionProgress.Failed(step, failure.second))
                return@flow
            }
            emit(ConnectionProgress.StepSucceeded(step))
        }
        val port = request.onvifPort ?: DETECTED_PORT
        emit(
            ConnectionProgress.Succeeded(
                ConnectionResult(
                    onvifPort = port,
                    mainStreamUri = "rtsp://${request.ip}:554/stream1",
                    subStreamUri = "rtsp://${request.ip}:554/stream2",
                ),
            ),
        )
    }

    private fun failureFor(ip: String): Pair<ConnectionStep, ConnectionError>? = when (ip.substringAfterLast('.')) {
        "250" -> ConnectionStep.CREDENTIALS to ConnectionError.WRONG_CREDENTIALS
        "251" -> ConnectionStep.CAMERA_FOUND to ConnectionError.NO_ONVIF
        "252" -> ConnectionStep.CAMERA_FOUND to ConnectionError.CAMERA_NOT_FOUND
        else -> null
    }

    companion object {
        const val DEFAULT_STEP_DELAY_MILLIS = 600L

        /** Port the fake pretends to have detected when none is given. */
        const val DETECTED_PORT = 8899
    }
}
