package by.overpas.mauth.feature.add.importing

data class ImportScannerState(
    val notice: ImportNotice? = null,
    val isTorchOn: Boolean = false,
    val isTorchAvailable: Boolean = false,
    val readMarks: List<Boolean> = emptyList(),
    val accountsFound: Int = 0,
    val missingNumbers: List<Int> = emptyList(),
    val isMissingCodesShown: Boolean = false,
)
