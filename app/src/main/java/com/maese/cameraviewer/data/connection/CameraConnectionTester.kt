package com.maese.cameraviewer.data.connection

import kotlinx.coroutines.flow.Flow

/** Steps of the connection test, in the order they run. */
enum class ConnectionStep {
    /** The camera answered on the network (and speaks ONVIF). */
    CAMERA_FOUND,

    /** The username and password were accepted. */
    CREDENTIALS,

    /** The video profiles (main / sub stream) were read via `GetProfiles`. */
    VIDEO_PROFILES,

    /** The RTSP URL was obtained via `GetStreamUri` and the video starts. */
    RECEIVING_VIDEO,
}

/** Why a connection test failed. */
enum class ConnectionError {
    CAMERA_NOT_FOUND,
    WRONG_CREDENTIALS,
    NO_ONVIF,
}

/** What the connection test needs. [onvifPort] `null` means "detect it automatically". */
data class ConnectionRequest(
    val ip: String,
    val username: String,
    val password: String,
    val onvifPort: Int?,
)

/** Result of a successful connection test. */
data class ConnectionResult(
    val onvifPort: Int,
    val mainStreamUri: String,
    val subStreamUri: String?,
)

/** Progress of a connection test, emitted step by step. */
sealed interface ConnectionProgress {
    data class StepStarted(val step: ConnectionStep) : ConnectionProgress
    data class StepSucceeded(val step: ConnectionStep) : ConnectionProgress

    /** Terminal: [step] failed with [error]. Nothing is emitted after it. */
    data class Failed(val step: ConnectionStep, val error: ConnectionError) : ConnectionProgress

    /** Terminal: every step passed. Nothing is emitted after it. */
    data class Succeeded(val result: ConnectionResult) : ConnectionProgress
}

/**
 * Tests the connection to a camera and gets its RTSP URLs.
 *
 * The flow emits [ConnectionProgress.StepStarted] / [ConnectionProgress.StepSucceeded] for each
 * [ConnectionStep] in order, and ends with exactly one [ConnectionProgress.Succeeded] or
 * [ConnectionProgress.Failed].
 */
interface CameraConnectionTester {
    fun test(request: ConnectionRequest): Flow<ConnectionProgress>
}
