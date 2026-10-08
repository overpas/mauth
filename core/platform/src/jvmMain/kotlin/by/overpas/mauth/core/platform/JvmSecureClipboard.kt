package by.overpas.mauth.core.platform

import java.awt.datatransfer.Clipboard
import java.awt.datatransfer.StringSelection

internal class JvmSecureClipboard(private val clipboard: () -> Clipboard) : SecureClipboard {

    override val hasSystemConfirmation: Boolean = false

    override fun copy(text: String) {
        val selection = StringSelection(text)
        clipboard().setContents(selection, selection)
    }
}
