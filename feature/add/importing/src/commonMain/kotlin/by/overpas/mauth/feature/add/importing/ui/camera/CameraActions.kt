package by.overpas.mauth.feature.add.importing.ui.camera

import androidx.compose.runtime.Stable

@Stable
internal data class CameraActions(
    val onDismiss: () -> Unit,
    val onUseCameraClick: () -> Unit,
    val onEnterManuallyClick: () -> Unit,
    val onOpenSettingsClick: () -> Unit,
)
