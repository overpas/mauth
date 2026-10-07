package by.overpas.mauth.core.design.theme

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

internal fun <T : Any> flatbirdLocal(default: T): ProvidableCompositionLocal<T> =
    staticCompositionLocalOf { default }
