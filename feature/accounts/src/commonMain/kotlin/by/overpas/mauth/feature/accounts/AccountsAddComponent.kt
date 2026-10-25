package by.overpas.mauth.feature.accounts

interface AccountsAddComponent {

    fun onNewAccountClick()

    fun onNewAccountMenuDismiss()

    fun onScanClick()

    fun onEnterManuallyClick()

    fun onImportClick()

    fun onCameraAccessStepDismiss()

    fun onUseCameraClick()

    fun onCameraAccessResult(isGranted: Boolean)

    fun onOpenSettingsClick()

    fun onCameraOffManualClick()
}
