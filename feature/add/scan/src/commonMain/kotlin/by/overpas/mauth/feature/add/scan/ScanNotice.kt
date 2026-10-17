package by.overpas.mauth.feature.add.scan

sealed interface ScanNotice {

    data object NotAnAccount : ScanNotice

    data class Duplicate(
        val issuer: String?,
        val name: String?,
    ) : ScanNotice

    data object CameraError : ScanNotice

    data object SaveFailed : ScanNotice
}
