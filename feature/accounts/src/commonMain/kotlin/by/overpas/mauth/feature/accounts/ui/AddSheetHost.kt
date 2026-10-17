package by.overpas.mauth.feature.accounts.ui

import androidx.compose.runtime.Composable
import by.overpas.mauth.feature.accounts.add.AddSheet

@Composable
internal fun AddSheetHost(
    sheet: AddSheet?,
    onDismiss: () -> Unit,
    onUseCameraClick: () -> Unit,
    onEnterManuallyClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
) {
    when (sheet) {
        AddSheet.CameraRationale -> CameraRationaleSheet(onDismiss = onDismiss, onConfirm = onUseCameraClick)

        AddSheet.CameraOff -> CameraOffSheet(
            onDismiss = onDismiss,
            onEnterManually = onEnterManuallyClick,
            onOpenSettings = onOpenSettingsClick,
        )

        null -> Unit
    }
}
