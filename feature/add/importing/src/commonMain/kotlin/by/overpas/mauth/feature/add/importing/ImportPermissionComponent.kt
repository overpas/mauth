package by.overpas.mauth.feature.add.importing

interface ImportPermissionComponent {

    fun onCameraAccessStepDismiss()

    fun onUseCameraClick()

    fun onCameraAccessResult(isGranted: Boolean)

    fun onOpenSettingsClick()

    fun onCameraOffManualClick()
}
