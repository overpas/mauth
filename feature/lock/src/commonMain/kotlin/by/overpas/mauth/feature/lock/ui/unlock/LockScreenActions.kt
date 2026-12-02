package by.overpas.mauth.feature.lock.ui.unlock

import androidx.compose.runtime.Stable

@Stable
internal data class LockScreenActions(
    val onUnlockClick: () -> Unit,
    val onOpenSettingsClick: () -> Unit,
)
