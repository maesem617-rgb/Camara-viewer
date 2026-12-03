package com.maese.cameraviewer.data

import com.maese.cameraviewer.data.connection.ConnectionError
import com.maese.cameraviewer.data.connection.ConnectionProgress
import com.maese.cameraviewer.data.connection.ConnectionRequest
import com.maese.cameraviewer.data.connection.ConnectionStep
import com.maese.cameraviewer.data.connection.FakeCameraConnectionTester
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FakeCameraConnectionTesterTest {

    private val tester = FakeCameraConnectionTester()
    private fun request(ip: String, port: Int? = null) = ConnectionRequest(ip, "admin", "secreto", port)

    @Test
    fun `success runs the four steps, 600 ms each`() = runTest {
        val progress = tester.test(request("192.168.1.20")).toList()
        assertEquals(2400L, currentTime)
        assertEquals(9, progress.size)
        val result = (progress.last() as ConnectionProgress.Succeeded).result
        assertEquals(FakeCameraConnectionTester.DETECTED_PORT, result.onvifPort)
        assertEquals("rtsp://192.168.1.20:554/stream1", result.mainStreamUri)
        assertEquals("rtsp://192.168.1.20:554/stream2", result.subStreamUri)
    }

    @Test
    fun `typed port is returned`() = runTest {
        val progress = tester.test(request("192.168.1.20", port = 8000)).toList()
        assertEquals(8000, (progress.last() as ConnectionProgress.Succeeded).result.onvifPort)
    }

    @Test
    fun `special IPs fail with each error`() = runTest {
        assertEquals(
            ConnectionProgress.Failed(ConnectionStep.CREDENTIALS, ConnectionError.WRONG_CREDENTIALS),
            tester.test(request("192.168.1.250")).toList().last(),
        )
        assertEquals(
            ConnectionProgress.Failed(ConnectionStep.CAMERA_FOUND, ConnectionError.NO_ONVIF),
            tester.test(request("192.168.1.251")).toList().last(),
        )
        assertEquals(
            ConnectionProgress.Failed(ConnectionStep.CAMERA_FOUND, ConnectionError.CAMERA_NOT_FOUND),
            tester.test(request("192.168.1.252")).toList().last(),
        )
    }
}
