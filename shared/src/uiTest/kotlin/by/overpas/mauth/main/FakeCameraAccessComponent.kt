package by.overpas.mauth.main

import by.overpas.mauth.core.camera.access.CameraAccessComponent
import by.overpas.mauth.core.camera.access.CameraAccessState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeCameraAccessComponent : CameraAccessComponent {

    override val state: StateFlow<CameraAccessState> = MutableStateFlow(CameraAccessState())

    override fun onStepDismiss() =
        Unit

    override fun onUseCameraClick() =
        Unit

    override fun onResult(isGranted: Boolean) =
        Unit

    override fun onOpenSettingsClick() =
        Unit

    override fun onEnterManuallyClick() =
        Unit
}
