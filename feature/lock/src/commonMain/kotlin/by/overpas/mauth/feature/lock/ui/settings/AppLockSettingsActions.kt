package by.overpas.mauth.feature.lock.ui.settings

import androidx.compose.runtime.Stable

@Stable
internal data class AppLockSettingsActions(
    val onBackClick: () -> Unit,
    val onSwitchClick: () -> Unit,
    val onSetUpScreenLockClick: () -> Unit,
)
