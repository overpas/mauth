package by.overpas.mauth.core.platform

interface SecureClipboard {

    val hasSystemConfirmation: Boolean

    fun copy(text: String)
}
