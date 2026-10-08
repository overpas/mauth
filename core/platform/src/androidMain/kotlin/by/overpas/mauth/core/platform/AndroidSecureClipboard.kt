package by.overpas.mauth.core.platform

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.PersistableBundle

internal const val EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE"

internal class AndroidSecureClipboard(private val context: Context) : SecureClipboard {

    override val hasSystemConfirmation: Boolean = true

    override fun copy(text: String) {
        val clip = ClipData.newPlainText("", text)
        clip.description.extras = PersistableBundle().apply {
            putBoolean(EXTRA_IS_SENSITIVE, true)
        }
        context.getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
    }
}
