package by.overpas.mauth.feature.add.importing.ui

import by.overpas.mauth.core.camera.access.CameraAccessComponent
import by.overpas.mauth.feature.add.importing.ImportComponent
import by.overpas.mauth.feature.add.importing.ImportScannerComponent

data class ImportScreen(
    val component: ImportComponent,
    val scanner: ImportScannerComponent,
    val cameraAccess: CameraAccessComponent,
)
