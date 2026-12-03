package com.maese.cameraviewer.domain

/** Fields of the camera form, in the order they appear on screen. */
enum class CameraField {
    NAME,
    IP,
    RTSP_URL,
    USERNAME,
    PASSWORD,
    ONVIF_PORT,
}

/** Validation errors. The UI turns each one into a Spanish message. */
enum class FieldError {
    REQUIRED,
    NAME_TOO_LONG,
    INVALID_IP,
    INVALID_PORT,
    INVALID_RTSP_URL,
}

/** What the user typed in the form. */
data class CameraFormInput(
    val name: String = "",
    val ip: String = "",
    val username: String = "",
    val password: String = "",
    val onvifPort: String = "",
    val advancedMode: Boolean = false,
    val rtspUrl: String = "",
)

/**
 * Result of [CameraFormValidator.validate].
 *
 * @property errors one error per invalid field (only the fields of the current mode are checked).
 * @property firstInvalidField the first field with an error, in on-screen order; the UI moves the
 *   focus there.
 */
data class CameraFormValidation(val errors: Map<CameraField, FieldError>) {
    val isValid: Boolean get() = errors.isEmpty()
    val firstInvalidField: CameraField? get() = CameraField.entries.firstOrNull { it in errors }
}

/**
 * Validates the camera form. Pure Kotlin, no Android dependencies.
 *
 * **Normal mode (ONVIF):** name, IP, username and password are required; the ONVIF port is optional.
 *
 * **Advanced mode (manual RTSP URL):** the user types name + RTSP URL, and the IP and ONVIF port
 * fields are hidden. This is the simplest option: the IP is *not* asked twice, it is taken from the
 * URL's host (see [hostFromRtspUrl]) so the mosaic can still show it. Username and password are
 * optional, because many RTSP URLs carry the credentials inside (`rtsp://user:pass@host/…`) or the
 * camera has no password.
 */
object CameraFormValidator {

    const val NAME_MAX_LENGTH = 30
    private const val RTSP_SCHEME = "rtsp://"

    /** Four numbers 0–255, no leading zeros ("01"), no spaces, nothing else. */
    private val IPV4_PART = "(25[0-5]|2[0-4][0-9]|1[0-9]{2}|[1-9]?[0-9])"
    private val IPV4 = Regex("^$IPV4_PART(\\.$IPV4_PART){3}$")

    fun validate(input: CameraFormInput): CameraFormValidation {
        val errors = buildMap {
            nameError(input.name)?.let { put(CameraField.NAME, it) }
            if (input.advancedMode) {
                rtspUrlError(input.rtspUrl)?.let { put(CameraField.RTSP_URL, it) }
            } else {
                ipError(input.ip)?.let { put(CameraField.IP, it) }
                if (input.username.isBlank()) put(CameraField.USERNAME, FieldError.REQUIRED)
                if (input.password.isEmpty()) put(CameraField.PASSWORD, FieldError.REQUIRED)
                portError(input.onvifPort)?.let { put(CameraField.ONVIF_PORT, it) }
            }
        }
        return CameraFormValidation(errors)
    }

    fun isValidIpv4(ip: String): Boolean = IPV4.matches(ip)

    /** The port typed by the user, or `null` if the field is empty (detect it automatically). */
    fun parsePort(port: String): Int? = port.toIntOrNull()

    /**
     * Host of an `rtsp://` URL, without the credentials and port, or `null` if there is none.
     * `rtsp://admin:1234@192.168.1.20:554/live` → `192.168.1.20`.
     */
    fun hostFromRtspUrl(url: String): String? {
        if (!url.startsWith(RTSP_SCHEME, ignoreCase = true)) return null
        val authority = url.substring(RTSP_SCHEME.length).substringBefore('/')
        val host = authority.substringAfterLast('@').substringBefore(':')
        return host.ifEmpty { null }
    }

    private fun nameError(name: String): FieldError? = when {
        name.isBlank() -> FieldError.REQUIRED
        name.trim().length > NAME_MAX_LENGTH -> FieldError.NAME_TOO_LONG
        else -> null
    }

    private fun ipError(ip: String): FieldError? = when {
        ip.isEmpty() -> FieldError.REQUIRED
        !isValidIpv4(ip) -> FieldError.INVALID_IP
        else -> null
    }

    private fun portError(port: String): FieldError? {
        if (port.isEmpty()) return null
        if (!port.all { it in '0'..'9' }) return FieldError.INVALID_PORT
        val value = port.toIntOrNull() ?: return FieldError.INVALID_PORT
        return if (value in 1..65535) null else FieldError.INVALID_PORT
    }

    private fun rtspUrlError(url: String): FieldError? = when {
        url.isEmpty() -> FieldError.REQUIRED
        url.any { it.isWhitespace() } -> FieldError.INVALID_RTSP_URL
        hostFromRtspUrl(url) == null -> FieldError.INVALID_RTSP_URL
        else -> null
    }
}
