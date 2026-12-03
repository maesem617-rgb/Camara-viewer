package com.maese.cameraviewer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.maese.cameraviewer.ui.theme.Accent
import com.maese.cameraviewer.ui.theme.BorderStrong
import com.maese.cameraviewer.ui.theme.Field
import com.maese.cameraviewer.ui.theme.Inter
import com.maese.cameraviewer.ui.theme.JetBrainsMono
import com.maese.cameraviewer.ui.theme.Live
import com.maese.cameraviewer.ui.theme.OverlayText
import com.maese.cameraviewer.ui.theme.TextSecondary

/** Height of a text field: well above the 44dp minimum for 3 m viewing. */
val TextFieldHeight = 56.dp
private val FieldCorner = 10.dp
private val FieldShape = RoundedCornerShape(FieldCorner)

/**
 * Lets the keyboard's "Next" key hand the open keyboard over to the next field of a form.
 * Provide one per form with [LocalKeyboardHandoff]; without it, "Next" just moves the focus.
 */
@Stable
class KeyboardHandoff {
    internal var pending by mutableStateOf(false)
}

val LocalKeyboardHandoff = compositionLocalOf<KeyboardHandoff?> { null }

/**
 * Single-line text field for the TV remote, following docs/design.md.
 *
 * - Amber focus ring when focused.
 * - D-pad **up/down** always move the focus to the previous/next element (a single-line field
 *   has no use for them), so the user can walk the form with the arrows.
 * - Moving the focus onto the field does **not** open the on-screen keyboard (it would cover the
 *   form on every arrow press). **OK** on the remote opens it.
 * - The keyboard's action key moves to the next field keeping the keyboard open
 *   ([ImeAction.Next]) or closes it and moves to the next element ([ImeAction.Done]).
 *
 * @param error message shown under the field in the "live" red; replaces [helper].
 * @param monospace use JetBrains Mono (IP addresses, URLs).
 * @param secure hide the text (passwords). [revealSecure] shows it.
 * @param trailing optional content to the right of the field (e.g. a "Show" button).
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    fieldModifier: Modifier = Modifier,
    enabled: Boolean = true,
    error: String? = null,
    helper: String? = null,
    placeholder: String? = null,
    monospace: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    secure: Boolean = false,
    revealSecure: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val handoff = LocalKeyboardHandoff.current

    // The text lives in a TextFieldState; keep it in sync with the String owned by the ViewModel.
    val state = rememberTextFieldState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentValue by rememberUpdatedState(value)
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collect { text -> if (text != currentValue) currentOnValueChange(text) }
    }
    LaunchedEffect(value) {
        if (state.text.toString() != value) state.setTextAndPlaceCursorAtEnd(value)
    }

    // The keyboard opens only when asked (OK, or "Next" from the previous field). Turning
    // showKeyboardOnFocus on while the field is focused starts the input session and shows it.
    var keyboardRequested by remember { mutableStateOf(false) }
    LaunchedEffect(focused) {
        if (focused) {
            if (handoff?.pending == true) {
                handoff.pending = false
                keyboardRequested = true
            }
        } else {
            keyboardRequested = false
        }
    }

    val textStyle = TextStyle(
        fontFamily = if (monospace) JetBrainsMono else Inter,
        fontSize = 18.sp,
        color = OverlayText,
    )
    val keyboardOptions = KeyboardOptions(
        keyboardType = keyboardType,
        imeAction = imeAction,
        autoCorrectEnabled = false,
        showKeyboardOnFocus = keyboardRequested,
    )
    val onKeyboardAction = KeyboardActionHandler {
        if (imeAction == ImeAction.Next) {
            handoff?.pending = true
            focusManager.moveFocus(FocusDirection.Down)
        } else {
            keyboard?.hide()
            keyboardRequested = false
            focusManager.moveFocus(FocusDirection.Down)
        }
    }
    val decorator = TextFieldDecorator { innerTextField ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(TextFieldHeight)
                .background(Field, FieldShape)
                .border(width = 1.dp, color = if (error != null) Live else BorderStrong, shape = FieldShape)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (state.text.isEmpty() && placeholder != null) {
                Text(text = placeholder, style = textStyle.copy(color = TextSecondary))
            }
            innerTextField()
        }
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (focused) Accent else TextSecondary,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val textFieldModifier = fieldModifier
                .fillMaxWidth()
                .height(TextFieldHeight)
                .focusRing(focused = focused, cornerRadius = FieldCorner)
                .semantics { if (error != null) error(error) }
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (event.key) {
                        Key.DirectionUp -> focusManager.moveFocus(FocusDirection.Up)
                        Key.DirectionDown -> focusManager.moveFocus(FocusDirection.Down)
                        Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> {
                            if (keyboardRequested) keyboard?.show() else keyboardRequested = true
                            true
                        }
                        else -> false
                    }
                }
            // The weight goes on a wrapper: BasicSecureTextField does not pass its modifier's
            // weight up to the Row, so the trailing button would get no width.
            Box(modifier = Modifier.weight(1f)) {
                if (secure) {
                    BasicSecureTextField(
                        state = state,
                        modifier = textFieldModifier,
                        enabled = enabled,
                        textStyle = textStyle,
                        keyboardOptions = keyboardOptions,
                        onKeyboardAction = onKeyboardAction,
                        interactionSource = interactionSource,
                        cursorBrush = SolidColor(Accent),
                        decorator = decorator,
                        textObfuscationMode = if (revealSecure) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
                    )
                } else {
                    BasicTextField(
                        state = state,
                        modifier = textFieldModifier,
                        enabled = enabled,
                        textStyle = textStyle,
                        keyboardOptions = keyboardOptions,
                        onKeyboardAction = onKeyboardAction,
                        lineLimits = TextFieldLineLimits.SingleLine,
                        interactionSource = interactionSource,
                        cursorBrush = SolidColor(Accent),
                        decorator = decorator,
                    )
                }
            }
            trailing?.invoke()
        }
        when {
            error != null -> Text(text = error, style = MaterialTheme.typography.bodySmall, color = Live)
            helper != null -> Text(text = helper, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}
