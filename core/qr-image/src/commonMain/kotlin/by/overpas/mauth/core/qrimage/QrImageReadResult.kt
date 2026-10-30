package by.overpas.mauth.core.qrimage

sealed interface QrImageReadResult {

    data class Codes(val texts: List<String>) : QrImageReadResult

    data object NoCode : QrImageReadResult

    data object Unreadable : QrImageReadResult
}
