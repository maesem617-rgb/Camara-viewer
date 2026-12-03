package com.maese.cameraviewer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.maese.cameraviewer.AppContainer
import com.maese.cameraviewer.ui.cameraform.CameraFormRoute
import com.maese.cameraviewer.ui.cameraform.CameraFormViewModel
import com.maese.cameraviewer.ui.mosaic.MosaicRoute
import com.maese.cameraviewer.ui.mosaic.MosaicViewModel

/** Navigation routes of the app. */
object Routes {
    const val MOSAIC = "mosaic"
    const val CAMERA_ID = "cameraId"

    /** Add (no id) or edit (with id) a camera. */
    const val CAMERA_FORM = "camera_form?$CAMERA_ID={$CAMERA_ID}"

    fun addCamera() = "camera_form"
    fun editCamera(id: String) = "camera_form?$CAMERA_ID=$id"
}

/**
 * App navigation graph. The remote's Back button returns from the form to the mosaic
 * (the form handles Back itself, see CameraFormRoute).
 */
@Composable
fun AppNavHost(
    container: AppContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Routes.MOSAIC,
        modifier = modifier,
    ) {
        composable(Routes.MOSAIC) {
            val viewModel: MosaicViewModel = viewModel(
                factory = viewModelFactory { initializer { MosaicViewModel(container.cameraRepository) } },
            )
            MosaicRoute(
                viewModel = viewModel,
                onAddCamera = { navController.navigate(Routes.addCamera()) },
                onEditCamera = { id -> navController.navigate(Routes.editCamera(id)) },
            )
        }
        composable(
            route = Routes.CAMERA_FORM,
            arguments = listOf(
                navArgument(Routes.CAMERA_ID) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
        ) { entry ->
            val cameraId = entry.arguments?.getString(Routes.CAMERA_ID)
            val viewModel: CameraFormViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        CameraFormViewModel(container.cameraRepository, container.connectionTester, cameraId)
                    }
                },
            )
            CameraFormRoute(
                viewModel = viewModel,
                onClose = {
                    // Ignore a second Close while the exit animation runs.
                    if (navController.currentBackStackEntry == entry) navController.popBackStack()
                },
            )
        }
    }
}
