package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.core.camera.access.CameraAccessSheet

data class ImportState(
    val cameraSheet: CameraAccessSheet? = null,
    val isCameraAccessRequested: Boolean = false,
    val scanner: ImportScannerState = ImportScannerState(),
    val review: ImportReviewState = ImportReviewState(),
)
