package by.overpas.mauth.feature.accounts

import kotlinx.coroutines.flow.Flow

interface AccountsEntryPermissionComponent {

    val cameraAccessRequests: Flow<Unit>

    fun onCameraSheetDismiss()

    fun onUseCameraClick()

    fun onCameraAccessResult(isGranted: Boolean)

    fun onOpenSettingsClick()
}
