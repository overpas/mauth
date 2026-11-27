package by.overpas.mauth.feature.lock

data class AppLockSettingsState(
    val isEnabled: Boolean = false,
    val hasScreenLock: Boolean = true,
    val isPromptRequested: Boolean = false,
)
