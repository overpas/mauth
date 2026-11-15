package by.overpas.mauth.core.design.ui

import android.view.Window
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

private class AndroidWindowSecurity(private val window: Window) : WindowSecurity {

    override fun secure() {
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }

    override fun release() {
        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }
}

@Composable
internal actual fun rememberWindowSecurity(): WindowSecurity? {
    val window = LocalActivity.current?.window
    return remember(window) { window?.let(::AndroidWindowSecurity) }
}
