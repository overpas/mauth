package by.overpas.mauth.feature.lock

data class LockScreenState(
    val isChecking: Boolean = true,
    val hasScreenLock: Boolean = true,
    val isPromptRequested: Boolean = false,
)
