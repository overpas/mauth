package by.overpas.mauth.feature.add.importing

interface ImportScannerComponent {

    fun onCodeRead(text: String)

    fun onTorchClick()

    fun onTorchAvailabilityChange(isAvailable: Boolean)

    fun onCameraError()

    fun onStopScanningClick()

    fun onScanMissingClick()

    fun onReviewFoundClick()

    fun onCancelClick()
}
