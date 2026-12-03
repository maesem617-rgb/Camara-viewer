package com.maese.cameraviewer.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maese.cameraviewer.ui.theme.Accent

/** Width of the amber focus ring. */
val FocusRingWidth = 3.dp

/** How far the soft glow spreads beyond the ring. */
private val GlowSpread = 14.dp
private const val GlowSteps = 7
private const val GlowMaxAlpha = 0.30f

/**
 * Draws the amber focus ring (3dp border + soft glow) around the element when [focused] is true.
 *
 * The ring is drawn *outside* the element's bounds, so it never covers its content.
 *
 * @param cornerRadius corner radius of the element; the ring follows it.
 * @param gap empty space between the element and the ring (useful when the element itself is amber).
 */
fun Modifier.focusRing(
    focused: Boolean,
    cornerRadius: Dp,
    gap: Dp = 0.dp,
    color: Color = Accent,
): Modifier = drawWithContent {
    drawContent()
    if (focused) drawFocusRing(cornerRadius, gap, color)
}

/**
 * Same as [focusRing], but tracks focus by itself. Place it **before** the focusable element
 * (or on the modifier you pass to a focusable component), e.g.
 * `Modifier.amberFocusRing(12.dp).focusable()`.
 */
fun Modifier.amberFocusRing(
    cornerRadius: Dp,
    gap: Dp = 0.dp,
): Modifier = composed {
    var focused by remember { mutableStateOf(false) }
    this
        .onFocusChanged { focused = it.hasFocus }
        .focusRing(focused, cornerRadius, gap)
}

private fun DrawScope.drawFocusRing(cornerRadius: Dp, gap: Dp, color: Color) {
    val ring = FocusRingWidth.toPx()
    val gapPx = gap.toPx()
    val radius = cornerRadius.toPx()

    // Soft glow: concentric bands that fade out away from the ring.
    val step = GlowSpread.toPx() / GlowSteps
    for (i in 0 until GlowSteps) {
        val fade = 1f - i.toFloat() / GlowSteps
        drawOutline(
            color = color.copy(alpha = GlowMaxAlpha * fade * fade),
            outset = gapPx + ring + step * (i + 0.5f),
            strokeWidth = step,
            baseRadius = radius,
        )
    }

    // Solid ring.
    drawOutline(color = color, outset = gapPx + ring / 2f, strokeWidth = ring, baseRadius = radius)
}

private fun DrawScope.drawOutline(color: Color, outset: Float, strokeWidth: Float, baseRadius: Float) {
    drawRoundRect(
        color = color,
        topLeft = Offset(-outset, -outset),
        size = Size(size.width + outset * 2f, size.height + outset * 2f),
        cornerRadius = CornerRadius(baseRadius + outset),
        style = Stroke(width = strokeWidth),
    )
}
