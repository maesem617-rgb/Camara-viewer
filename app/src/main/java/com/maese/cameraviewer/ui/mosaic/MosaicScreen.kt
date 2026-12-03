package com.maese.cameraviewer.ui.mosaic

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import com.maese.cameraviewer.R
import com.maese.cameraviewer.data.Camera
import com.maese.cameraviewer.ui.components.PrimaryButton
import com.maese.cameraviewer.ui.components.focusRing
import com.maese.cameraviewer.ui.theme.Accent
import com.maese.cameraviewer.ui.theme.Background
import com.maese.cameraviewer.ui.theme.Border
import com.maese.cameraviewer.ui.theme.BorderSubtle
import com.maese.cameraviewer.ui.theme.CamaraViewerTheme
import com.maese.cameraviewer.ui.theme.CameraTile
import com.maese.cameraviewer.ui.theme.MonoTextStyle
import com.maese.cameraviewer.ui.theme.OnAccent
import com.maese.cameraviewer.ui.theme.Panel
import com.maese.cameraviewer.ui.theme.TextPrimary
import com.maese.cameraviewer.ui.theme.TextSecondary

/** Test tags, shared with the UI tests. */
object MosaicTags {
    const val ADD_CAMERA_BUTTON = "button_add_camera"
    const val ADD_CAMERA_CARD = "card_add_camera"
    const val CAMERA_COUNT = "camera_count"
    fun cameraCard(id: String) = "card_camera_$id"
}

@Composable
fun MosaicRoute(
    viewModel: MosaicViewModel,
    onAddCamera: () -> Unit,
    onEditCamera: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MosaicScreen(state = state, onAddCamera = onAddCamera, onEditCamera = onEditCamera)
}

/**
 * Home screen. Without cameras it shows the empty state; with cameras, a simple list of cards
 * (name + IP). The video grid is US-03.
 */
@Composable
fun MosaicScreen(
    state: MosaicUiState,
    onAddCamera: () -> Unit,
    onEditCamera: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background),
    ) {
        MosaicTopBar(cameraCount = state.cameras.size)
        val contentModifier = Modifier
            .fillMaxWidth()
            .weight(1f)
        when {
            state.isLoading -> Spacer(contentModifier)
            state.cameras.isEmpty() -> EmptyMosaic(onAddCamera = onAddCamera, modifier = contentModifier)
            else -> CameraList(
                cameras = state.cameras,
                onAddCamera = onAddCamera,
                onEditCamera = onEditCamera,
                modifier = contentModifier,
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun MosaicTopBar(cameraCount: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(horizontal = 48.dp)
                .padding(top = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Accent, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_videocam),
                    contentDescription = null,
                    tint = OnAccent,
                    modifier = Modifier.size(24.dp),
                )
            }
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
            Text(
                text = pluralStringResource(R.plurals.mosaic_camera_count, cameraCount, cameraCount),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier
                    .border(1.dp, Border, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .testTag(MosaicTags.CAMERA_COUNT),
            )
        }
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(BorderSubtle),
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun EmptyMosaic(onAddCamera: () -> Unit, modifier: Modifier = Modifier) {
    val focusRequester = remember { FocusRequester() }
    // The main action must have the focus as soon as the screen opens (and when coming back).
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Column(
        modifier = modifier.padding(horizontal = 48.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(Panel, CircleShape)
                .border(1.dp, Border, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_videocam),
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(44.dp),
            )
        }
        Spacer(Modifier.height(28.dp))
        Text(
            text = stringResource(R.string.mosaic_empty_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.mosaic_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 520.dp),
        )
        Spacer(Modifier.height(36.dp))
        PrimaryButton(
            text = stringResource(R.string.mosaic_add_camera),
            onClick = onAddCamera,
            icon = painterResource(R.drawable.ic_add),
            modifier = Modifier
                .focusRequester(focusRequester)
                .testTag(MosaicTags.ADD_CAMERA_BUTTON),
        )
    }
}

@Composable
private fun CameraList(
    cameras: List<Camera>,
    onAddCamera: () -> Unit,
    onEditCamera: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val firstCardFocus = remember { FocusRequester() }
    // Something must always have the focus: start on the first camera.
    LaunchedEffect(Unit) { firstCardFocus.requestFocus() }

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier,
        // Room around the cards for the focus ring and its glow.
        contentPadding = PaddingValues(horizontal = 48.dp, vertical = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        items(cameras, key = { it.id }) { camera ->
            val isFirst = camera.id == cameras.first().id
            MosaicCard(
                onClick = { onEditCamera(camera.id) },
                modifier = Modifier
                    .then(if (isFirst) Modifier.focusRequester(firstCardFocus) else Modifier)
                    .testTag(MosaicTags.cameraCard(camera.id)),
            ) {
                CameraCardContent(camera)
            }
        }
        item(key = "add") {
            MosaicCard(onClick = onAddCamera, modifier = Modifier.testTag(MosaicTags.ADD_CAMERA_CARD)) {
                AddCameraCardContent()
            }
        }
    }
}

private val CardCorner = 14.dp
private val CardShape = RoundedCornerShape(CardCorner)

/** Focusable card of the camera list: amber ring + glow when focused. */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun MosaicCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .focusRing(focused = focused, cornerRadius = CardCorner),
        shape = ClickableSurfaceDefaults.shape(shape = CardShape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = Panel,
            contentColor = TextPrimary,
            focusedContainerColor = CameraTile,
            focusedContentColor = TextPrimary,
            pressedContainerColor = CameraTile,
            pressedContentColor = TextPrimary,
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f, pressedScale = 0.98f),
        interactionSource = interactionSource,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(1.dp, BorderSubtle, CardShape)
                .padding(20.dp),
        ) {
            content()
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CameraCardContent(camera: Camera) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
            painter = painterResource(R.drawable.ic_videocam),
            contentDescription = null,
            tint = Accent,
            modifier = Modifier.size(28.dp),
        )
        Text(
            text = camera.name,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = camera.ip,
            style = MonoTextStyle,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (camera.manualRtspUrl != null) {
            Text(
                text = stringResource(R.string.mosaic_manual_url),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun AddCameraCardContent() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_add),
            contentDescription = null,
            tint = Accent,
            modifier = Modifier.size(32.dp),
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.mosaic_add_camera),
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
        )
    }
}

@Preview(device = "id:tv_1080p")
@Composable
private fun MosaicEmptyPreview() {
    CamaraViewerTheme {
        MosaicScreen(state = MosaicUiState(isLoading = false), onAddCamera = {}, onEditCamera = {})
    }
}

@Preview(device = "id:tv_1080p")
@Composable
private fun MosaicWithCamerasPreview() {
    CamaraViewerTheme {
        MosaicScreen(
            state = MosaicUiState(
                isLoading = false,
                cameras = listOf(
                    Camera("1", "Entrada", "192.168.1.20", "admin", "x", 8899, null, null, null),
                    Camera("2", "Cochera", "192.168.1.21", "admin", "x", 80, null, null, null),
                ),
            ),
            onAddCamera = {},
            onEditCamera = {},
        )
    }
}
