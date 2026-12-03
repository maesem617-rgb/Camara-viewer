package com.maese.cameraviewer.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.maese.cameraviewer.ui.theme.Accent
import com.maese.cameraviewer.ui.theme.BorderStrong
import com.maese.cameraviewer.ui.theme.CamaraViewerTheme
import com.maese.cameraviewer.ui.theme.Field
import com.maese.cameraviewer.ui.theme.OnAccent
import com.maese.cameraviewer.ui.theme.TextPrimary

/** Buttons are at least 56dp high: comfortably above the 44dp minimum for 3 m viewing. */
val ButtonMinHeight = 56.dp
private val ButtonCorner = 12.dp
private val ButtonShape = RoundedCornerShape(ButtonCorner)

/** Main action of a screen: amber background with dark text. Focused: amber ring + glow. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: Painter? = null,
) {
    AppButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        icon = icon,
        containerColor = Accent,
        contentColor = OnAccent,
        border = null,
        // The button is already amber, so leave a gap to make the ring stand out.
        ringGap = 3.dp,
    )
}

/** Secondary action: graphite background with a border. Focused: amber background + ring. */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: Painter? = null,
) {
    AppButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        icon = icon,
        containerColor = Field,
        contentColor = TextPrimary,
        border = BorderStroke(1.dp, BorderStrong),
        ringGap = 0.dp,
    )
}

/**
 * Low-emphasis action shown as amber text (e.g. "Advanced mode"). Focused: amber background +
 * ring, like any other button, so the focus is always visible.
 */
@Composable
fun LinkButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    AppButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        icon = null,
        containerColor = Color.Transparent,
        contentColor = Accent,
        border = null,
        ringGap = 0.dp,
    )
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    icon: Painter?,
    containerColor: Color,
    contentColor: Color,
    border: BorderStroke?,
    ringGap: Dp,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()

    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = ButtonMinHeight)
            .focusRing(focused = focused, cornerRadius = ButtonCorner, gap = ringGap),
        enabled = enabled,
        shape = ClickableSurfaceDefaults.shape(shape = ButtonShape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = containerColor,
            contentColor = contentColor,
            focusedContainerColor = Accent,
            focusedContentColor = OnAccent,
            pressedContainerColor = Accent,
            pressedContentColor = OnAccent,
            disabledContainerColor = containerColor.copy(alpha = 0.4f),
            disabledContentColor = contentColor.copy(alpha = 0.6f),
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f, pressedScale = 0.98f),
        border = ClickableSurfaceDefaults.border(
            border = border?.let { Border(it, shape = ButtonShape) } ?: Border.None,
            focusedBorder = Border.None,
            pressedBorder = Border.None,
        ),
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 28.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(painter = icon, contentDescription = null, modifier = Modifier.size(22.dp))
            }
            Text(text = text, style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
        }
    }
}

@Preview(device = "id:tv_1080p", backgroundColor = 0xFF0B0E13, showBackground = true)
@Composable
private fun ButtonsPreview() {
    CamaraViewerTheme {
        Row(Modifier.padding(32.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            PrimaryButton(text = "Probar y guardar", onClick = {})
            SecondaryButton(text = "Cancelar", onClick = {})
        }
    }
}
