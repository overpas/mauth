package by.overpas.mauth.core.design.ui

import androidx.compose.runtime.Composable

internal interface WindowSecurity {

    fun secure()

    fun release()
}

@Composable
internal expect fun rememberWindowSecurity(): WindowSecurity?
