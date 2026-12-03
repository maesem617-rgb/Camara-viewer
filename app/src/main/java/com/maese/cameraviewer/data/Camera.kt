package com.maese.cameraviewer.data

/**
 * A camera added by the user.
 *
 * @property ip IPv4 address of the camera. In advanced mode it is the host taken from [manualRtspUrl].
 * @property onvifPort ONVIF port that answered the connection test, or the one the user typed.
 *   `null` for cameras added in advanced mode (no ONVIF).
 * @property mainStreamUri high-quality RTSP URL obtained via ONVIF (`GetStreamUri`).
 * @property subStreamUri low-quality RTSP URL obtained via ONVIF, if the camera has a sub stream.
 * @property manualRtspUrl RTSP URL typed by hand in advanced mode, for cameras without ONVIF.
 */
data class Camera(
    val id: String,
    val name: String,
    val ip: String,
    val username: String,
    val password: String,
    val onvifPort: Int?,
    val mainStreamUri: String?,
    val subStreamUri: String?,
    val manualRtspUrl: String?,
)
