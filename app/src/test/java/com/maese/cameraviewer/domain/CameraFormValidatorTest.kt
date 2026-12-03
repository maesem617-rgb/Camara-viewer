package com.maese.cameraviewer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraFormValidatorTest {

    private val valid = CameraFormInput(
        name = "Entrada",
        ip = "192.168.1.20",
        username = "admin",
        password = "secreto",
        onvifPort = "",
    )

    private fun errorsOf(input: CameraFormInput) = CameraFormValidator.validate(input).errors

    @Test
    fun `valid form has no errors`() {
        val result = CameraFormValidator.validate(valid)
        assertTrue(result.isValid)
        assertNull(result.firstInvalidField)
    }

    // --- IP ---

    @Test
    fun `valid IPv4 addresses are accepted`() {
        listOf("192.168.1.20", "10.0.0.1", "0.0.0.0", "255.255.255.255", "172.16.254.3", "1.2.3.4", "100.99.250.199")
            .forEach { assertTrue("$it should be valid", CameraFormValidator.isValidIpv4(it)) }
    }

    @Test
    fun `invalid IPv4 addresses are rejected`() {
        listOf(
            "192.168.01.5", // leading zero
            "192.168.1.05",
            "00.1.1.1",
            "256.1.1.1", // out of range
            "192.168.1.300",
            "192.168.1", // 3 parts
            "192.168.1.1.1", // 5 parts
            "192.168.1.", // empty part
            ".192.168.1.1",
            "192..168.1",
            " 192.168.1.1", // spaces
            "192.168.1.1 ",
            "192.168. 1.1",
            "192.168.1.a", // letters
            "camara.local",
            "-1.2.3.4",
            "1,2,3,4",
            "١٩٢.١٦٨.١.١", // non-ASCII digits
        ).forEach { assertFalse("'$it' should be invalid", CameraFormValidator.isValidIpv4(it)) }
    }

    @Test
    fun `empty IP is required and wrong IP is invalid`() {
        assertEquals(FieldError.REQUIRED, errorsOf(valid.copy(ip = ""))[CameraField.IP])
        assertEquals(FieldError.INVALID_IP, errorsOf(valid.copy(ip = "192.168.01.5"))[CameraField.IP])
    }

    // --- Name ---

    @Test
    fun `name is required`() {
        assertEquals(FieldError.REQUIRED, errorsOf(valid.copy(name = ""))[CameraField.NAME])
        assertEquals(FieldError.REQUIRED, errorsOf(valid.copy(name = "   "))[CameraField.NAME])
    }

    @Test
    fun `name has at most 30 characters`() {
        assertNull(errorsOf(valid.copy(name = "a".repeat(30)))[CameraField.NAME])
        assertEquals(FieldError.NAME_TOO_LONG, errorsOf(valid.copy(name = "a".repeat(31)))[CameraField.NAME])
        // Surrounding spaces do not count.
        assertNull(errorsOf(valid.copy(name = "  " + "a".repeat(30) + "  "))[CameraField.NAME])
    }

    // --- Username / password ---

    @Test
    fun `username and password are required in normal mode`() {
        val errors = errorsOf(valid.copy(username = " ", password = ""))
        assertEquals(FieldError.REQUIRED, errors[CameraField.USERNAME])
        assertEquals(FieldError.REQUIRED, errors[CameraField.PASSWORD])
    }

    @Test
    fun `a password made of spaces is accepted`() {
        assertNull(errorsOf(valid.copy(password = "  "))[CameraField.PASSWORD])
    }

    // --- ONVIF port ---

    @Test
    fun `port is optional`() {
        assertNull(errorsOf(valid.copy(onvifPort = ""))[CameraField.ONVIF_PORT])
    }

    @Test
    fun `ports from 1 to 65535 are accepted`() {
        listOf("1", "80", "8000", "8080", "8899", "2020", "65535")
            .forEach { assertNull("port $it", errorsOf(valid.copy(onvifPort = it))[CameraField.ONVIF_PORT]) }
    }

    @Test
    fun `invalid ports are rejected`() {
        listOf("0", "65536", "99999", "-1", "80a", " 80", "8.0", "+80", "12345678901")
            .forEach {
                assertEquals("port '$it'", FieldError.INVALID_PORT, errorsOf(valid.copy(onvifPort = it))[CameraField.ONVIF_PORT])
            }
    }

    @Test
    fun `parsePort returns null when empty`() {
        assertNull(CameraFormValidator.parsePort(""))
        assertEquals(8080, CameraFormValidator.parsePort("8080"))
    }

    // --- Advanced mode ---

    private val advanced = CameraFormInput(name = "Bodega", advancedMode = true, rtspUrl = "rtsp://192.168.1.25:554/live")

    @Test
    fun `advanced mode needs only name and RTSP URL`() {
        assertTrue(CameraFormValidator.validate(advanced).isValid)
    }

    @Test
    fun `advanced mode ignores IP, username, password and port`() {
        val result = CameraFormValidator.validate(advanced.copy(ip = "not an ip", onvifPort = "0"))
        assertTrue(result.isValid)
    }

    @Test
    fun `RTSP URL must start with rtsp and have a host`() {
        assertEquals(FieldError.REQUIRED, errorsOf(advanced.copy(rtspUrl = ""))[CameraField.RTSP_URL])
        listOf("http://192.168.1.25/live", "192.168.1.25:554/live", "rtsp://", "rtsp:///live", "rtsp://user:pass@/live", "rtsp://cam era/live")
            .forEach {
                assertEquals("'$it'", FieldError.INVALID_RTSP_URL, errorsOf(advanced.copy(rtspUrl = it))[CameraField.RTSP_URL])
            }
    }

    @Test
    fun `host is taken from the RTSP URL`() {
        assertEquals("192.168.1.25", CameraFormValidator.hostFromRtspUrl("rtsp://192.168.1.25:554/live"))
        assertEquals("192.168.1.25", CameraFormValidator.hostFromRtspUrl("rtsp://admin:p4ss@192.168.1.25/stream1"))
        assertEquals("camara.local", CameraFormValidator.hostFromRtspUrl("RTSP://camara.local"))
        assertNull(CameraFormValidator.hostFromRtspUrl("http://192.168.1.25"))
    }

    // --- Order ---

    @Test
    fun `first invalid field follows the on-screen order`() {
        val result = CameraFormValidator.validate(CameraFormInput(name = "Ok", ip = "x", onvifPort = "0"))
        assertEquals(CameraField.IP, result.firstInvalidField)
        assertEquals(
            setOf(CameraField.IP, CameraField.USERNAME, CameraField.PASSWORD, CameraField.ONVIF_PORT),
            result.errors.keys,
        )
        assertEquals(CameraField.NAME, CameraFormValidator.validate(CameraFormInput()).firstInvalidField)
    }
}
