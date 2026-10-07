package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.platform.SecureClipboard

class FakeSecureClipboard(override val hasSystemConfirmation: Boolean = false) : SecureClipboard {

    private val copiedTexts = mutableListOf<String>()

    val copied: List<String>
        get() = copiedTexts

    override fun copy(text: String) {
        copiedTexts += text
    }
}
