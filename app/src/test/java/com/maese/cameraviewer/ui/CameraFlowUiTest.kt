package com.maese.cameraviewer.ui

import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.maese.cameraviewer.AppContainer
import com.maese.cameraviewer.data.Camera
import com.maese.cameraviewer.data.InMemoryCameraRepository
import com.maese.cameraviewer.data.connection.FakeCameraConnectionTester
import com.maese.cameraviewer.domain.CameraField
import com.maese.cameraviewer.ui.cameraform.CameraFormTags
import com.maese.cameraviewer.ui.mosaic.MosaicTags
import com.maese.cameraviewer.ui.navigation.AppNavHost
import com.maese.cameraviewer.ui.theme.CamaraViewerTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** UI tests of the add / edit camera flow, run on the JVM with Robolectric. */
@RunWith(AndroidJUnit4::class)
class CameraFlowUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun launchApp(cameras: List<Camera> = emptyList()) {
        // No delay between steps so the fake connection test finishes immediately.
        val container = AppContainer(
            cameraRepository = InMemoryCameraRepository(cameras),
            connectionTester = FakeCameraConnectionTester(stepDelayMillis = 0),
        )
        composeRule.setContent {
            CamaraViewerTheme { AppNavHost(container = container) }
        }
        composeRule.waitForIdle()
    }

    private fun field(field: CameraField) = composeRule.onNodeWithTag(CameraFormTags.field(field))

    @Test
    fun emptyMosaic_focusesAddCameraButton() {
        launchApp()
        composeRule.onNodeWithTag(MosaicTags.ADD_CAMERA_BUTTON).assertIsFocused()
        composeRule.onNodeWithTag(MosaicTags.CAMERA_COUNT).assertTextEquals("0 cámaras")
    }

    @Test
    fun openingAddCamera_focusesNameField() {
        launchApp()
        composeRule.onNodeWithTag(MosaicTags.ADD_CAMERA_BUTTON).click()
        composeRule.waitForIdle()

        field(CameraField.NAME).assertIsFocused()
    }

    /** Covers the intermittent Back problem seen while testing PR #18. */
    @Test
    fun backFromAddCamera_returnsToMosaicWithFocusOnButton() {
        launchApp()
        composeRule.onNodeWithTag(MosaicTags.ADD_CAMERA_BUTTON).click()
        composeRule.waitForIdle()
        field(CameraField.NAME).assertIsFocused()

        // A real Back key event, as sent by the remote.
        Espresso.pressBack()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(MosaicTags.ADD_CAMERA_BUTTON).assertIsFocused()
        composeRule.onNodeWithTag(CameraFormTags.field(CameraField.NAME)).assertDoesNotExist()
    }

    @Test
    fun cancel_returnsToMosaicWithoutSaving() {
        launchApp()
        composeRule.onNodeWithTag(MosaicTags.ADD_CAMERA_BUTTON).click()
        field(CameraField.NAME).performTextInput("Entrada")

        composeRule.onNodeWithTag(CameraFormTags.CANCEL).click()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(MosaicTags.ADD_CAMERA_BUTTON).assertIsFocused()
        composeRule.onNodeWithTag(MosaicTags.CAMERA_COUNT).assertTextEquals("0 cámaras")
    }

    @Test
    fun invalidForm_focusesFirstFieldWithError() {
        launchApp()
        composeRule.onNodeWithTag(MosaicTags.ADD_CAMERA_BUTTON).click()
        field(CameraField.NAME).performTextInput("Entrada")
        field(CameraField.IP).performTextInput("192.168.01.5")

        composeRule.onNodeWithTag(CameraFormTags.SAVE).click()
        composeRule.waitForIdle()

        field(CameraField.IP).assertIsFocused()
        composeRule.onNodeWithText("Escribe una IP válida", substring = true).assertExists()
    }

    @Test
    fun addingValidCamera_showsItInMosaic() {
        launchApp()
        composeRule.onNodeWithTag(MosaicTags.ADD_CAMERA_BUTTON).click()
        field(CameraField.NAME).performTextInput("Entrada")
        field(CameraField.IP).performTextInput("192.168.1.20")
        field(CameraField.USERNAME).performTextInput("admin")
        field(CameraField.PASSWORD).performTextInput("secreto")

        composeRule.onNodeWithTag(CameraFormTags.SAVE).click()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(MosaicTags.CAMERA_COUNT).assertTextEquals("1 cámara")
        composeRule.onNodeWithText("Entrada").assertExists()
        composeRule.onNodeWithText("192.168.1.20").assertExists()
        composeRule.onNodeWithTag(MosaicTags.ADD_CAMERA_CARD).assertExists()
    }

    @Test
    fun cardOpensEditModeAndDeleteAsksForConfirmation() {
        val camera = Camera("cam-1", "Cochera", "192.168.1.30", "admin", "secreto", 8000, null, null, null)
        launchApp(cameras = listOf(camera))
        composeRule.onNodeWithTag(MosaicTags.cameraCard(camera.id)).assertIsFocused().click()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Editar cámara").assertExists()
        field(CameraField.NAME).assertTextEquals("Cochera")
        field(CameraField.IP).assertTextEquals("192.168.1.30")

        composeRule.onNodeWithTag(CameraFormTags.DELETE).click()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("¿Eliminar cámara?").assertExists()
        composeRule.onNodeWithTag(CameraFormTags.DELETE_CONFIRM).click()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(MosaicTags.CAMERA_COUNT).assertTextEquals("0 cámaras")
        composeRule.onNodeWithTag(MosaicTags.ADD_CAMERA_BUTTON).assertIsFocused()
    }
}

/**
 * Activates a TV button/card the way OK on the remote does. TV Material surfaces react to the
 * remote's keys, not to touch, so `performClick()` (a touch gesture) would not trigger them.
 */
private fun SemanticsNodeInteraction.click(): SemanticsNodeInteraction =
    performSemanticsAction(SemanticsActions.OnClick)
