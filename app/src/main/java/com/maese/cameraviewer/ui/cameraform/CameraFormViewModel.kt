package com.maese.cameraviewer.ui.cameraform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maese.cameraviewer.data.Camera
import com.maese.cameraviewer.data.CameraRepository
import com.maese.cameraviewer.data.connection.CameraConnectionTester
import com.maese.cameraviewer.data.connection.ConnectionError
import com.maese.cameraviewer.data.connection.ConnectionProgress
import com.maese.cameraviewer.data.connection.ConnectionRequest
import com.maese.cameraviewer.data.connection.ConnectionResult
import com.maese.cameraviewer.data.connection.ConnectionStep
import com.maese.cameraviewer.domain.CameraField
import com.maese.cameraviewer.domain.CameraFormInput
import com.maese.cameraviewer.domain.CameraFormValidator
import com.maese.cameraviewer.domain.FieldError
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class StepStatus { PENDING, RUNNING, SUCCESS, ERROR }

data class StepUi(val step: ConnectionStep, val status: StepStatus)

data class CameraFormUiState(
    val isEditing: Boolean = false,
    /** True while an existing camera is being loaded for editing. */
    val isLoading: Boolean = false,
    val input: CameraFormInput = CameraFormInput(),
    val passwordVisible: Boolean = false,
    val errors: Map<CameraField, FieldError> = emptyMap(),
    /** Connection test steps; `null` until the first test starts. */
    val steps: List<StepUi>? = null,
    val isTesting: Boolean = false,
    /** Error of the last connection test, if it failed. */
    val connectionError: ConnectionError? = null,
    val showDeleteConfirmation: Boolean = false,
)

/** One-off events for the screen. */
sealed interface CameraFormEvent {
    /** Move the focus to [field] (the first one with a validation error). */
    data class FocusField(val field: CameraField) : CameraFormEvent

    /** Go back to the mosaic. */
    data object Close : CameraFormEvent
}

/**
 * State of the "Add camera" / "Edit camera" form.
 *
 * @param cameraId id of the camera to edit, or `null` to add a new one.
 */
class CameraFormViewModel(
    private val repository: CameraRepository,
    private val connectionTester: CameraConnectionTester,
    private val cameraId: String? = null,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CameraFormUiState(isEditing = cameraId != null, isLoading = cameraId != null),
    )
    val uiState: StateFlow<CameraFormUiState> = _uiState.asStateFlow()

    private val _events = Channel<CameraFormEvent>(Channel.BUFFERED)
    val events: Flow<CameraFormEvent> = _events.receiveAsFlow()

    private var testJob: Job? = null

    init {
        if (cameraId != null) loadCamera(cameraId)
    }

    private fun loadCamera(id: String) {
        viewModelScope.launch {
            val camera = repository.get(id)
            if (camera == null) {
                // It was deleted meanwhile: nothing to edit.
                _events.send(CameraFormEvent.Close)
                return@launch
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    input = CameraFormInput(
                        name = camera.name,
                        ip = if (camera.manualRtspUrl == null) camera.ip else "",
                        username = camera.username,
                        password = camera.password,
                        onvifPort = camera.onvifPort?.toString().orEmpty(),
                        advancedMode = camera.manualRtspUrl != null,
                        rtspUrl = camera.manualRtspUrl.orEmpty(),
                    ),
                )
            }
        }
    }

    fun onNameChange(value: String) = updateField(CameraField.NAME) { copy(name = value) }
    fun onIpChange(value: String) = updateField(CameraField.IP) { copy(ip = value) }
    fun onUsernameChange(value: String) = updateField(CameraField.USERNAME) { copy(username = value) }
    fun onPasswordChange(value: String) = updateField(CameraField.PASSWORD) { copy(password = value) }
    fun onOnvifPortChange(value: String) = updateField(CameraField.ONVIF_PORT) { copy(onvifPort = value) }
    fun onRtspUrlChange(value: String) = updateField(CameraField.RTSP_URL) { copy(rtspUrl = value) }

    fun onTogglePasswordVisible() = _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }

    fun onToggleAdvancedMode() {
        if (_uiState.value.isTesting) return
        _uiState.update {
            it.copy(
                input = it.input.copy(advancedMode = !it.input.advancedMode),
                errors = emptyMap(),
                steps = null,
                connectionError = null,
            )
        }
    }

    /** "Test and save": validate, test the connection (ONVIF mode) and save. */
    fun onSave() {
        val state = _uiState.value
        if (state.isTesting || state.isLoading) return

        val validation = CameraFormValidator.validate(state.input)
        if (!validation.isValid) {
            _uiState.update { it.copy(errors = validation.errors) }
            validation.firstInvalidField?.let { _events.trySend(CameraFormEvent.FocusField(it)) }
            return
        }
        _uiState.update { it.copy(errors = emptyMap(), connectionError = null) }

        if (state.input.advancedMode) {
            // No ONVIF to test: the RTSP URL itself is checked when the video plays (US-02).
            viewModelScope.launch { saveAndClose(state.input, result = null) }
        } else {
            startConnectionTest(state.input)
        }
    }

    private fun startConnectionTest(input: CameraFormInput) {
        _uiState.update {
            it.copy(
                isTesting = true,
                steps = ConnectionStep.entries.map { step -> StepUi(step, StepStatus.PENDING) },
            )
        }
        val request = ConnectionRequest(
            ip = input.ip,
            username = input.username.trim(),
            password = input.password,
            onvifPort = CameraFormValidator.parsePort(input.onvifPort),
        )
        testJob = viewModelScope.launch {
            connectionTester.test(request).collect { progress ->
                when (progress) {
                    is ConnectionProgress.StepStarted -> setStep(progress.step, StepStatus.RUNNING)
                    is ConnectionProgress.StepSucceeded -> setStep(progress.step, StepStatus.SUCCESS)
                    is ConnectionProgress.Failed -> {
                        setStep(progress.step, StepStatus.ERROR)
                        _uiState.update { it.copy(isTesting = false, connectionError = progress.error) }
                    }
                    is ConnectionProgress.Succeeded -> saveAndClose(input, progress.result)
                }
            }
        }
    }

    private fun setStep(step: ConnectionStep, status: StepStatus) {
        _uiState.update { state ->
            state.copy(steps = state.steps?.map { if (it.step == step) it.copy(status = status) else it })
        }
    }

    private suspend fun saveAndClose(input: CameraFormInput, result: ConnectionResult?) {
        val manualUrl = input.rtspUrl.takeIf { input.advancedMode }
        val camera = Camera(
            id = cameraId ?: newId(),
            name = input.name.trim(),
            ip = if (manualUrl != null) CameraFormValidator.hostFromRtspUrl(manualUrl).orEmpty() else input.ip,
            username = input.username.trim(),
            password = input.password,
            onvifPort = result?.onvifPort,
            mainStreamUri = result?.mainStreamUri,
            subStreamUri = result?.subStreamUri,
            manualRtspUrl = manualUrl,
        )
        if (cameraId == null) repository.add(camera) else repository.update(camera)
        _uiState.update { it.copy(isTesting = false) }
        _events.send(CameraFormEvent.Close)
    }

    /** "Cancel" / Back: stop any test and leave without saving. */
    fun onCancel() {
        testJob?.cancel()
        _events.trySend(CameraFormEvent.Close)
    }

    fun onDeleteClick() {
        if (cameraId != null && !_uiState.value.isTesting) {
            _uiState.update { it.copy(showDeleteConfirmation = true) }
        }
    }

    fun onDeleteDismiss() = _uiState.update { it.copy(showDeleteConfirmation = false) }

    fun onDeleteConfirm() {
        val id = cameraId ?: return
        _uiState.update { it.copy(showDeleteConfirmation = false) }
        viewModelScope.launch {
            repository.delete(id)
            _events.send(CameraFormEvent.Close)
        }
    }

    private fun updateField(field: CameraField, change: CameraFormInput.() -> CameraFormInput) {
        if (_uiState.value.isTesting) return
        _uiState.update { it.copy(input = it.input.change(), errors = it.errors - field) }
    }
}
