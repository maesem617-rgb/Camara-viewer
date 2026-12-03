package com.maese.cameraviewer

import android.app.Application

class CameraViewerApplication : Application() {

    /** App-wide dependencies. See [AppContainer]. */
    val container: AppContainer by lazy { AppContainer() }
}
