package com.maese.cameraviewer.ui.addcamera

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.maese.cameraviewer.R
import com.maese.cameraviewer.ui.theme.Background
import com.maese.cameraviewer.ui.theme.CamaraViewerTheme
import com.maese.cameraviewer.ui.theme.TextPrimary

/** "Add camera" screen. For now only the title; the form comes with US-01 (#7). */
@Composable
fun AddCameraScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 48.dp, vertical = 36.dp),
    ) {
        Text(
            text = stringResource(R.string.add_camera_title),
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
        )
    }
}

@Preview(device = "id:tv_1080p")
@Composable
private fun AddCameraScreenPreview() {
    CamaraViewerTheme {
        AddCameraScreen()
    }
}
