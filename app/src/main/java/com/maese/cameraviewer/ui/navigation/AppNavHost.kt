package com.maese.cameraviewer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.maese.cameraviewer.ui.addcamera.AddCameraScreen
import com.maese.cameraviewer.ui.mosaic.MosaicScreen

/** Navigation routes of the app. */
object Routes {
    const val MOSAIC = "mosaic"
    const val ADD_CAMERA = "add_camera"
}

/**
 * App navigation graph. The remote's Back button pops the back stack (handled by NavHost),
 * so from "Add camera" it returns to the mosaic.
 */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Routes.MOSAIC,
        modifier = modifier,
    ) {
        composable(Routes.MOSAIC) {
            MosaicScreen(
                cameraCount = 0,
                onAddCamera = { navController.navigate(Routes.ADD_CAMERA) },
            )
        }
        composable(Routes.ADD_CAMERA) {
            AddCameraScreen()
        }
    }
}
