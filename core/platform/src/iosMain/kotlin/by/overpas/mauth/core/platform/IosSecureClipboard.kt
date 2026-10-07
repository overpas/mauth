package by.overpas.mauth.core.platform

import platform.UIKit.UIPasteboard
import platform.UIKit.UIPasteboardOptionLocalOnly

private const val PLAIN_TEXT_TYPE = "public.utf8-plain-text"

internal class IosSecureClipboard : SecureClipboard {

    override val hasSystemConfirmation: Boolean = false

    override fun copy(text: String) {
        UIPasteboard.generalPasteboard.setItems(
            items = listOf(mapOf(PLAIN_TEXT_TYPE to text)),
            options = mapOf(UIPasteboardOptionLocalOnly to true),
        )
    }
}
