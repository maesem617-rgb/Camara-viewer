package com.maese.cameraviewer.ui.cameraform

import com.maese.cameraviewer.MainDispatcherRule
import com.maese.cameraviewer.data.Camera
import com.maese.cameraviewer.data.InMemoryCameraRepository
import com.maese.cameraviewer.data.connection.ConnectionError
import com.maese.cameraviewer.data.connection.ConnectionStep
import com.maese.cameraviewer.data.connection.FakeCameraConnectionTester
import com.maese.cameraviewer.domain.CameraField
import com.maese.cameraviewer.domain.FieldError
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CameraFormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = InMemoryCameraRepository()
    private val tester = FakeCameraConnectionTester()

    private val existing = Camera(
        id = "cam-1",
        name = "Cochera",
        ip = "192.168.1.30",
        username = "admin",
        password = "secreto",
        onvifPort = 8000,
        mainStreamUri = "rtsp://192.168.1.30:554/stream1",
        subStreamUri = "rtsp://192.168.1.30:554/stream2",
        manualRtspUrl = null,
    )

    private fun runVmTest(block: suspend TestScope.() -> Unit) = runTest(mainDispatcherRule.dispatcher, testBody = block)

    private fun TestScope.newViewModel(cameraId: String? = null): Pair<CameraFormViewModel, List<CameraFormEvent>> {
        val vm = CameraFormViewModel(repository, tester, cameraId, newId = { "new-id" })
        val events = mutableListOf<CameraFormEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(events) }
        return vm to events
    }

    private fun CameraFormViewModel.fill(ip: String = "192.168.1.20", port: String = "") {
        onNameChange("Entrada")
        onIpChange(ip)
        onUsernameChange("admin")
        onPasswordChange("secreto")
        onOnvifPortChange(port)
    }

    private fun CameraFormViewModel.statusOf(step: ConnectionStep) =
        uiState.value.steps?.first { it.step == step }?.status

    // --- Validation ---

    @Test
    fun `invalid form shows errors, focuses the first one and does not test`() = runVmTest {
        val (vm, events) = newViewModel()
        vm.onNameChange("Entrada")
        vm.onIpChange("192.168.01.5")

        vm.onSave()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(FieldError.INVALID_IP, state.errors[CameraField.IP])
        assertEquals(FieldError.REQUIRED, state.errors[CameraField.USERNAME])
        assertEquals(FieldError.REQUIRED, state.errors[CameraField.PASSWORD])
        assertNull(state.steps)
        assertEquals(listOf(CameraFormEvent.FocusField(CameraField.IP)), events)
        assertTrue(repository.getAll().first().isEmpty())
    }

    @Test
    fun `editing a field clears its error`() = runVmTest {
        val (vm, _) = newViewModel()
        vm.onSave()
        assertEquals(FieldError.REQUIRED, vm.uiState.value.errors[CameraField.NAME])

        vm.onNameChange("Entrada")

        assertNull(vm.uiState.value.errors[CameraField.NAME])
        assertEquals(FieldError.REQUIRED, vm.uiState.value.errors[CameraField.IP])
    }

    // --- Connection test ---

    @Test
    fun `successful test shows the steps, saves the camera and closes`() = runVmTest {
        val (vm, events) = newViewModel()
        vm.fill()

        vm.onSave()
        runCurrent()
        assertTrue(vm.uiState.value.isTesting)
        assertEquals(StepStatus.RUNNING, vm.statusOf(ConnectionStep.CAMERA_FOUND))
        assertEquals(StepStatus.PENDING, vm.statusOf(ConnectionStep.CREDENTIALS))

        advanceTimeBy(700)
        assertEquals(StepStatus.SUCCESS, vm.statusOf(ConnectionStep.CAMERA_FOUND))
        assertEquals(StepStatus.RUNNING, vm.statusOf(ConnectionStep.CREDENTIALS))

        advanceUntilIdle()
        val saved = repository.getAll().first().single()
        assertEquals(
            Camera(
                id = "new-id",
                name = "Entrada",
                ip = "192.168.1.20",
                username = "admin",
                password = "secreto",
                onvifPort = FakeCameraConnectionTester.DETECTED_PORT,
                mainStreamUri = "rtsp://192.168.1.20:554/stream1",
                subStreamUri = "rtsp://192.168.1.20:554/stream2",
                manualRtspUrl = null,
            ),
            saved,
        )
        assertEquals(listOf(CameraFormEvent.Close), events)
    }

    @Test
    fun `typed ONVIF port is used`() = runVmTest {
        val (vm, _) = newViewModel()
        vm.fill(port = "2020")
        vm.onSave()
        advanceUntilIdle()
        assertEquals(2020, repository.getAll().first().single().onvifPort)
    }

    @Test
    fun `wrong password fails on the credentials step and lets the user edit`() = runVmTest {
        val (vm, events) = newViewModel()
        vm.fill(ip = "192.168.1.250")

        vm.onSave()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.isTesting)
        assertEquals(ConnectionError.WRONG_CREDENTIALS, state.connectionError)
        assertEquals(StepStatus.SUCCESS, vm.statusOf(ConnectionStep.CAMERA_FOUND))
        assertEquals(StepStatus.ERROR, vm.statusOf(ConnectionStep.CREDENTIALS))
        assertEquals(StepStatus.PENDING, vm.statusOf(ConnectionStep.VIDEO_PROFILES))
        assertTrue(repository.getAll().first().isEmpty())
        assertTrue(events.isEmpty())

        // The user can fix the data and try again.
        vm.onIpChange("192.168.1.21")
        assertEquals("192.168.1.21", vm.uiState.value.input.ip)
        vm.onSave()
        advanceUntilIdle()
        assertEquals(1, repository.getAll().first().size)
        assertEquals(listOf(CameraFormEvent.Close), events)
    }

    @Test
    fun `camera without ONVIF fails on the first step`() = runVmTest {
        val (vm, _) = newViewModel()
        vm.fill(ip = "192.168.1.251")
        vm.onSave()
        advanceUntilIdle()
        assertEquals(ConnectionError.NO_ONVIF, vm.uiState.value.connectionError)
        assertEquals(StepStatus.ERROR, vm.statusOf(ConnectionStep.CAMERA_FOUND))
        assertTrue(repository.getAll().first().isEmpty())
    }

    @Test
    fun `camera not found fails on the first step`() = runVmTest {
        val (vm, _) = newViewModel()
        vm.fill(ip = "192.168.1.252")
        vm.onSave()
        advanceUntilIdle()
        assertEquals(ConnectionError.CAMERA_NOT_FOUND, vm.uiState.value.connectionError)
        assertEquals(StepStatus.ERROR, vm.statusOf(ConnectionStep.CAMERA_FOUND))
        assertTrue(repository.getAll().first().isEmpty())
    }

    @Test
    fun `fields cannot change while testing`() = runVmTest {
        val (vm, _) = newViewModel()
        vm.fill()
        vm.onSave()
        runCurrent()
        vm.onNameChange("Otro")
        assertEquals("Entrada", vm.uiState.value.input.name)
    }

    // --- Cancel ---

    @Test
    fun `cancel closes without saving, even during a test`() = runVmTest {
        val (vm, events) = newViewModel()
        vm.fill()
        vm.onSave()
        advanceTimeBy(700)

        vm.onCancel()
        advanceUntilIdle()

        assertTrue(repository.getAll().first().isEmpty())
        assertEquals(listOf(CameraFormEvent.Close), events)
    }

    // --- Advanced mode ---

    @Test
    fun `advanced mode saves the manual URL without testing`() = runVmTest {
        val (vm, events) = newViewModel()
        vm.onToggleAdvancedMode()
        vm.onNameChange("Bodega")
        vm.onRtspUrlChange("rtsp://admin:p4ss@192.168.1.25:554/live")

        vm.onSave()
        advanceUntilIdle()

        assertNull(vm.uiState.value.steps)
        val saved = repository.getAll().first().single()
        assertEquals("192.168.1.25", saved.ip)
        assertEquals("rtsp://admin:p4ss@192.168.1.25:554/live", saved.manualRtspUrl)
        assertNull(saved.onvifPort)
        assertNull(saved.mainStreamUri)
        assertEquals(listOf(CameraFormEvent.Close), events)
    }

    @Test
    fun `invalid RTSP URL is reported in advanced mode`() = runVmTest {
        val (vm, events) = newViewModel()
        vm.onToggleAdvancedMode()
        vm.onNameChange("Bodega")
        vm.onRtspUrlChange("http://192.168.1.25/live")
        vm.onSave()
        advanceUntilIdle()
        assertEquals(FieldError.INVALID_RTSP_URL, vm.uiState.value.errors[CameraField.RTSP_URL])
        assertEquals(listOf(CameraFormEvent.FocusField(CameraField.RTSP_URL)), events)
    }

    // --- Edit and delete ---

    @Test
    fun `edit mode loads the camera`() = runVmTest {
        repository.add(existing)
        val (vm, _) = newViewModel(cameraId = existing.id)
        assertTrue(vm.uiState.value.isLoading)

        advanceUntilIdle()

        val state = vm.uiState.value
        assertTrue(state.isEditing)
        assertFalse(state.isLoading)
        assertEquals("Cochera", state.input.name)
        assertEquals("192.168.1.30", state.input.ip)
        assertEquals("admin", state.input.username)
        assertEquals("secreto", state.input.password)
        assertEquals("8000", state.input.onvifPort)
        assertFalse(state.input.advancedMode)
    }

    @Test
    fun `saving in edit mode updates the same camera`() = runVmTest {
        repository.add(existing)
        val (vm, events) = newViewModel(cameraId = existing.id)
        advanceUntilIdle()

        vm.onNameChange("Cochera nueva")
        vm.onSave()
        advanceUntilIdle()

        val cameras = repository.getAll().first()
        assertEquals(1, cameras.size)
        assertEquals(existing.id, cameras.single().id)
        assertEquals("Cochera nueva", cameras.single().name)
        assertEquals(listOf(CameraFormEvent.Close), events)
    }

    @Test
    fun `delete asks for confirmation and can be dismissed`() = runVmTest {
        repository.add(existing)
        val (vm, events) = newViewModel(cameraId = existing.id)
        advanceUntilIdle()

        vm.onDeleteClick()
        assertTrue(vm.uiState.value.showDeleteConfirmation)
        vm.onDeleteDismiss()
        advanceUntilIdle()

        assertFalse(vm.uiState.value.showDeleteConfirmation)
        assertEquals(1, repository.getAll().first().size)
        assertTrue(events.isEmpty())
    }

    @Test
    fun `confirming delete removes the camera and closes`() = runVmTest {
        repository.add(existing)
        val (vm, events) = newViewModel(cameraId = existing.id)
        advanceUntilIdle()

        vm.onDeleteClick()
        vm.onDeleteConfirm()
        advanceUntilIdle()

        assertTrue(repository.getAll().first().isEmpty())
        assertEquals(listOf(CameraFormEvent.Close), events)
    }

    @Test
    fun `delete is not available when adding`() = runVmTest {
        val (vm, _) = newViewModel()
        vm.onDeleteClick()
        assertFalse(vm.uiState.value.showDeleteConfirmation)
    }

    @Test
    fun `editing a camera that no longer exists closes the form`() = runVmTest {
        val (_, events) = newViewModel(cameraId = "missing")
        advanceUntilIdle()
        assertEquals(listOf(CameraFormEvent.Close), events)
    }
}
