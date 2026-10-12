package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.platform.SecureClipboard

class FakeSecureClipboard(override val hasSystemConfirmation: Boolean = false) : SecureClipboard {

    val copied: List<String>
        field = mutableListOf()

    override fun copy(text: String) {
        copied += text
    }
}
