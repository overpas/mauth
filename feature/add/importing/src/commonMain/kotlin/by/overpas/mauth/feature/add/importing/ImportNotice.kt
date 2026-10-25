package by.overpas.mauth.feature.add.importing

sealed interface ImportNotice {

    data class CodeRead(
        val number: Int,
        val total: Int,
        val accounts: Int,
    ) : ImportNotice

    data object NotATransferCode : ImportNotice

    data object AnotherExport : ImportNotice

    data object CameraError : ImportNotice

    data object ReviewFailed : ImportNotice
}
