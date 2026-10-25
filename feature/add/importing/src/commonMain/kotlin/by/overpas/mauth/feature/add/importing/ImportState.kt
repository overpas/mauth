package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.core.camera.access.CameraAccessStep

data class ImportState(
    val cameraAccessStep: CameraAccessStep? = null,
    val isCameraAccessRequested: Boolean = false,
    val scanner: ImportScannerState = ImportScannerState(),
    val review: ImportReviewState = ImportReviewState(),
    val isMissingCodesShown: Boolean = false,
)
