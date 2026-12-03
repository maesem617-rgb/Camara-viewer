package com.maese.cameraviewer.ui.cameraform

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.maese.cameraviewer.R
import com.maese.cameraviewer.data.connection.ConnectionError
import com.maese.cameraviewer.data.connection.ConnectionStep
import com.maese.cameraviewer.domain.CameraField
import com.maese.cameraviewer.domain.CameraFormValidator
import com.maese.cameraviewer.domain.FieldError
import com.maese.cameraviewer.ui.components.AppTextField
import com.maese.cameraviewer.ui.components.KeyboardHandoff
import com.maese.cameraviewer.ui.components.LocalKeyboardHandoff
import com.maese.cameraviewer.ui.components.LinkButton
import com.maese.cameraviewer.ui.components.PrimaryButton
import com.maese.cameraviewer.ui.components.SecondaryButton
import com.maese.cameraviewer.ui.theme.Accent
import com.maese.cameraviewer.ui.theme.Background
import com.maese.cameraviewer.ui.theme.BorderStrong
import com.maese.cameraviewer.ui.theme.BorderSubtle
import com.maese.cameraviewer.ui.theme.CamaraViewerTheme
import com.maese.cameraviewer.ui.theme.CameraTile
import com.maese.cameraviewer.ui.theme.Connected
import com.maese.cameraviewer.ui.theme.Live
import com.maese.cameraviewer.ui.theme.OnAccent
import com.maese.cameraviewer.ui.theme.Panel
import com.maese.cameraviewer.ui.theme.TextPrimary
import com.maese.cameraviewer.ui.theme.TextSecondary

/** Test tags, shared with the UI tests. */
object CameraFormTags {
    fun field(field: CameraField) = "field_${field.name.lowercase()}"
    const val SAVE = "button_save"
    const val CANCEL = "button_cancel"
    const val DELETE = "button_delete"
    const val MODE = "button_mode"
    const val DELETE_CONFIRM = "button_delete_confirm"
    const val DELETE_CANCEL = "button_delete_cancel"
    const val STEPS = "connection_steps"
}

/** Connects [CameraFormViewModel] to the screen: events, focus and Back. */
@Composable
fun CameraFormRoute(viewModel: CameraFormViewModel, onClose: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequesters = remember { CameraField.entries.associateWith { FocusRequester() } }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is CameraFormEvent.FocusField -> focusRequesters.getValue(event.field).requestFocus()
                CameraFormEvent.Close -> onClose()
            }
        }
    }

    // The Name field gets the focus as soon as the form is ready.
    LaunchedEffect(state.isLoading) {
        if (!state.isLoading) focusRequesters.getValue(CameraField.NAME).requestFocus()
    }

    // Back = Cancel: leave without saving (and stop a running test).
    BackHandler(enabled = !state.showDeleteConfirmation) { viewModel.onCancel() }

    CameraFormScreen(
        state = state,
        focusRequesters = focusRequesters,
        onNameChange = viewModel::onNameChange,
        onIpChange = viewModel::onIpChange,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onOnvifPortChange = viewModel::onOnvifPortChange,
        onRtspUrlChange = viewModel::onRtspUrlChange,
        onTogglePasswordVisible = viewModel::onTogglePasswordVisible,
        onToggleAdvancedMode = viewModel::onToggleAdvancedMode,
        onSave = viewModel::onSave,
        onCancel = viewModel::onCancel,
        onDelete = viewModel::onDeleteClick,
        onDeleteConfirm = viewModel::onDeleteConfirm,
        onDeleteDismiss = viewModel::onDeleteDismiss,
    )
}

@Composable
fun CameraFormScreen(
    state: CameraFormUiState,
    focusRequesters: Map<CameraField, FocusRequester>,
    onNameChange: (String) -> Unit,
    onIpChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onOnvifPortChange: (String) -> Unit,
    onRtspUrlChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onToggleAdvancedMode: () -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    onDeleteConfirm: () -> Unit,
    onDeleteDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(start = 28.dp, end = 48.dp, top = 28.dp),
    ) {
        Text(
            text = stringResource(if (state.isEditing) R.string.edit_camera_title else R.string.add_camera_title),
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
            // Align with the fields, which have extra padding for the focus ring.
            modifier = Modifier.padding(start = 20.dp),
        )
        Row(modifier = Modifier.weight(1f)) {
            FormColumn(
                state = state,
                focusRequesters = focusRequesters,
                onNameChange = onNameChange,
                onIpChange = onIpChange,
                onUsernameChange = onUsernameChange,
                onPasswordChange = onPasswordChange,
                onOnvifPortChange = onOnvifPortChange,
                onRtspUrlChange = onRtspUrlChange,
                onTogglePasswordVisible = onTogglePasswordVisible,
                onToggleAdvancedMode = onToggleAdvancedMode,
                onSave = onSave,
                onCancel = onCancel,
                onDelete = onDelete,
                showDeleteConfirmation = state.showDeleteConfirmation,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(20.dp))
            SidePanel(state = state, modifier = Modifier.width(380.dp).padding(top = 20.dp))
        }
    }

    if (state.showDeleteConfirmation) {
        DeleteConfirmationDialog(
            cameraName = state.input.name,
            onConfirm = onDeleteConfirm,
            onDismiss = onDeleteDismiss,
        )
    }
}

@Composable
@OptIn(ExperimentalComposeUiApi::class)
private fun FormColumn(
    state: CameraFormUiState,
    focusRequesters: Map<CameraField, FocusRequester>,
    onNameChange: (String) -> Unit,
    onIpChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onOnvifPortChange: (String) -> Unit,
    onRtspUrlChange: (String) -> Unit,
    onTogglePasswordVisible: () -> Unit,
    onToggleAdvancedMode: () -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    showDeleteConfirmation: Boolean,
    modifier: Modifier = Modifier,
) {
    val input = state.input
    val advanced = input.advancedMode
    val enabled = !state.isTesting && !state.isLoading
    val deleteFocus = remember { FocusRequester() }
    val saveFocus = remember { FocusRequester() }

    // When the delete dialog closes without deleting, give the focus back to "Delete".
    var deleteDialogWasShown by remember { mutableStateOf(false) }
    LaunchedEffect(showDeleteConfirmation) {
        if (showDeleteConfirmation) {
            deleteDialogWasShown = true
        } else if (deleteDialogWasShown) {
            deleteFocus.requestFocus()
        }
    }

    fun Modifier.field(field: CameraField) =
        focusRequester(focusRequesters.getValue(field)).testTag(CameraFormTags.field(field))

    val keyboardHandoff = remember { KeyboardHandoff() }
    // Extra padding so the focus ring and its glow are not clipped by the scrolling container.
    CompositionLocalProvider(LocalKeyboardHandoff provides keyboardHandoff) {
        Column(
            modifier = modifier
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppTextField(
                value = input.name,
                onValueChange = onNameChange,
                label = stringResource(R.string.field_name),
                placeholder = stringResource(R.string.field_name_placeholder),
                error = state.errors[CameraField.NAME]?.let { errorText(it) },
                enabled = enabled,
                keyboardType = KeyboardType.Text,
                fieldModifier = Modifier.field(CameraField.NAME),
            )
            if (advanced) {
                AppTextField(
                    value = input.rtspUrl,
                    onValueChange = onRtspUrlChange,
                    label = stringResource(R.string.field_rtsp_url),
                    placeholder = stringResource(R.string.field_rtsp_url_placeholder),
                    error = state.errors[CameraField.RTSP_URL]?.let { errorText(it) },
                    enabled = enabled,
                    monospace = true,
                    keyboardType = KeyboardType.Uri,
                    fieldModifier = Modifier.field(CameraField.RTSP_URL),
                )
            } else {
                AppTextField(
                    value = input.ip,
                    onValueChange = onIpChange,
                    label = stringResource(R.string.field_ip),
                    placeholder = stringResource(R.string.field_ip_placeholder),
                    error = state.errors[CameraField.IP]?.let { errorText(it) },
                    enabled = enabled,
                    monospace = true,
                    // Decimal: number pad that also has the "." key.
                    keyboardType = KeyboardType.Decimal,
                    fieldModifier = Modifier.field(CameraField.IP),
                )
            }
            AppTextField(
                value = input.username,
                onValueChange = onUsernameChange,
                label = stringResource(if (advanced) R.string.field_username_optional else R.string.field_username),
                error = state.errors[CameraField.USERNAME]?.let { errorText(it) },
                enabled = enabled,
                fieldModifier = Modifier.field(CameraField.USERNAME),
            )
            AppTextField(
                value = input.password,
                onValueChange = onPasswordChange,
                label = stringResource(if (advanced) R.string.field_password_optional else R.string.field_password),
                error = state.errors[CameraField.PASSWORD]?.let { errorText(it) },
                enabled = enabled,
                keyboardType = KeyboardType.Password,
                secure = true,
                revealSecure = state.passwordVisible,
                imeAction = if (advanced) ImeAction.Done else ImeAction.Next,
                fieldModifier = Modifier.field(CameraField.PASSWORD),
                trailing = {
                    SecondaryButton(
                        text = stringResource(if (state.passwordVisible) R.string.password_hide else R.string.password_show),
                        onClick = onTogglePasswordVisible,
                    )
                },
            )
            if (!advanced) {
                AppTextField(
                    value = input.onvifPort,
                    onValueChange = onOnvifPortChange,
                    label = stringResource(R.string.field_onvif_port),
                    helper = stringResource(R.string.field_onvif_port_helper),
                    error = state.errors[CameraField.ONVIF_PORT]?.let { errorText(it) },
                    enabled = enabled,
                    monospace = true,
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                    fieldModifier = Modifier.field(CameraField.ONVIF_PORT),
                )
            }

            Row(
                modifier = Modifier
                    .padding(top = 8.dp)
                    // Coming down from the fields, always land on the main action, not on
                    // whichever button happens to be closest.
                    .focusProperties { enter = { saveFocus } }
                    .focusGroup(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                PrimaryButton(
                    text = stringResource(
                        when {
                            state.isTesting -> R.string.action_testing
                            advanced -> R.string.action_save
                            else -> R.string.action_test_and_save
                        },
                    ),
                    onClick = onSave,
                    modifier = Modifier
                        .focusRequester(saveFocus)
                        .testTag(CameraFormTags.SAVE),
                )
                SecondaryButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onCancel,
                    modifier = Modifier.testTag(CameraFormTags.CANCEL),
                )
            }
            // Less frequent actions go on their own rows: they do not fit next to the main
            // buttons at 3 m text sizes.
            if (state.isEditing) {
                SecondaryButton(
                    text = stringResource(R.string.action_delete),
                    onClick = onDelete,
                    enabled = !state.isTesting,
                    modifier = Modifier
                        .focusRequester(deleteFocus)
                        .testTag(CameraFormTags.DELETE),
                )
            }
            LinkButton(
                text = stringResource(if (advanced) R.string.action_onvif_mode else R.string.action_advanced_mode),
                onClick = onToggleAdvancedMode,
                enabled = !state.isTesting,
                modifier = Modifier.testTag(CameraFormTags.MODE),
            )
        }
    }
}

/** Right column: intro text, or the connection test with the preview box. */
@Composable
private fun SidePanel(state: CameraFormUiState, modifier: Modifier = Modifier) {
    // Scrollable as a fallback, so the error message is never cut off on small screens.
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        val steps = state.steps
        if (steps == null) {
            Text(
                text = stringResource(
                    if (state.input.advancedMode) R.string.camera_form_intro_advanced else R.string.camera_form_intro,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        } else {
            PreviewPlaceholder()
            ConnectionSteps(steps = steps, error = state.connectionError)
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun PreviewPlaceholder() {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .background(CameraTile, shape)
            .border(1.dp, BorderSubtle, shape)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_videocam),
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(32.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.preview_placeholder),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ConnectionSteps(steps: List<StepUi>, error: ConnectionError?) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, shape)
            .border(1.dp, BorderSubtle, shape)
            .padding(horizontal = 20.dp, vertical = 18.dp)
            .testTag(CameraFormTags.STEPS),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = stringResource(R.string.connection_test_title),
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
        )
        if (error != null) {
            Text(
                text = stringResource(
                    when (error) {
                        ConnectionError.CAMERA_NOT_FOUND -> R.string.connection_error_not_found
                        ConnectionError.WRONG_CREDENTIALS -> R.string.connection_error_wrong_credentials
                        ConnectionError.NO_ONVIF -> R.string.connection_error_no_onvif
                    },
                ),
                style = MaterialTheme.typography.bodySmall,
                color = Live,
            )
        }
        steps.forEach { StepRow(it) }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun StepRow(step: StepUi) {
    val (color, statusText) = when (step.status) {
        StepStatus.PENDING -> TextSecondary to R.string.step_status_pending
        StepStatus.RUNNING -> Accent to R.string.step_status_running
        StepStatus.SUCCESS -> Connected to R.string.step_status_success
        StepStatus.ERROR -> Live to R.string.step_status_error
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .then(
                    if (step.status == StepStatus.PENDING) {
                        Modifier.border(2.dp, BorderStrong, CircleShape)
                    } else {
                        Modifier.background(color, CircleShape)
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            val icon = when (step.status) {
                StepStatus.SUCCESS -> R.drawable.ic_check
                StepStatus.ERROR -> R.drawable.ic_close
                StepStatus.RUNNING -> R.drawable.ic_more
                StepStatus.PENDING -> null
            }
            if (icon != null) {
                Icon(painter = painterResource(icon), contentDescription = null, tint = OnAccent, modifier = Modifier.size(16.dp))
            }
        }
        Text(
            text = stringResource(step.step.labelRes()),
            style = MaterialTheme.typography.bodySmall,
            color = if (step.status == StepStatus.PENDING) TextSecondary else TextPrimary,
            modifier = Modifier.weight(1f),
        )
        Text(text = stringResource(statusText), style = MaterialTheme.typography.bodySmall, color = color)
    }
}

@Composable
private fun DeleteConfirmationDialog(cameraName: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        // Inside the dialog: its content lives in its own window and is composed separately.
        val cancelFocus = remember { FocusRequester() }
        // The safe option has the focus: deleting takes a deliberate move.
        LaunchedEffect(Unit) { cancelFocus.requestFocus() }
        val shape = RoundedCornerShape(16.dp)
        Column(
            modifier = Modifier
                .width(520.dp)
                .background(Panel, shape)
                .border(1.dp, BorderStrong, shape)
                .padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.delete_title),
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
            )
            Text(
                text = stringResource(R.string.delete_body, cameraName),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            Row(
                modifier = Modifier.padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SecondaryButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onDismiss,
                    modifier = Modifier
                        .focusRequester(cancelFocus)
                        .testTag(CameraFormTags.DELETE_CANCEL),
                )
                // Not the primary style: the destructive action must not look like the default.
                SecondaryButton(
                    text = stringResource(R.string.action_delete),
                    onClick = onConfirm,
                    modifier = Modifier.testTag(CameraFormTags.DELETE_CONFIRM),
                )
            }
        }
    }
}

@Composable
private fun errorText(error: FieldError): String = when (error) {
    FieldError.REQUIRED -> stringResource(R.string.error_required)
    FieldError.NAME_TOO_LONG -> pluralStringResource(
        R.plurals.error_name_too_long,
        CameraFormValidator.NAME_MAX_LENGTH,
        CameraFormValidator.NAME_MAX_LENGTH,
    )
    FieldError.INVALID_IP -> stringResource(R.string.error_invalid_ip)
    FieldError.INVALID_PORT -> stringResource(R.string.error_invalid_port)
    FieldError.INVALID_RTSP_URL -> stringResource(R.string.error_invalid_rtsp_url)
}

private fun ConnectionStep.labelRes(): Int = when (this) {
    ConnectionStep.CAMERA_FOUND -> R.string.step_camera_found
    ConnectionStep.CREDENTIALS -> R.string.step_credentials
    ConnectionStep.VIDEO_PROFILES -> R.string.step_video_profiles
    ConnectionStep.RECEIVING_VIDEO -> R.string.step_receiving_video
}

@Preview(device = "id:tv_1080p")
@Composable
private fun CameraFormScreenPreview() {
    CamaraViewerTheme {
        CameraFormScreen(
            state = CameraFormUiState(
                steps = listOf(
                    StepUi(ConnectionStep.CAMERA_FOUND, StepStatus.SUCCESS),
                    StepUi(ConnectionStep.CREDENTIALS, StepStatus.ERROR),
                    StepUi(ConnectionStep.VIDEO_PROFILES, StepStatus.PENDING),
                    StepUi(ConnectionStep.RECEIVING_VIDEO, StepStatus.PENDING),
                ),
                connectionError = ConnectionError.WRONG_CREDENTIALS,
            ),
            focusRequesters = CameraField.entries.associateWith { FocusRequester() },
            onNameChange = {}, onIpChange = {}, onUsernameChange = {}, onPasswordChange = {},
            onOnvifPortChange = {}, onRtspUrlChange = {}, onTogglePasswordVisible = {},
            onToggleAdvancedMode = {}, onSave = {}, onCancel = {}, onDelete = {},
            onDeleteConfirm = {}, onDeleteDismiss = {},
        )
    }
}
