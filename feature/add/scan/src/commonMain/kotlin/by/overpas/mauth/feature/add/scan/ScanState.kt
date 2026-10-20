package by.overpas.mauth.feature.add.scan

data class ScanState(
    val notice: ScanNotice? = null,
    val isTorchOn: Boolean = false,
    val isTorchAvailable: Boolean = false,
)
