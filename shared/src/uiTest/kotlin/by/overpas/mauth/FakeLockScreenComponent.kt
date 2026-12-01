package by.overpas.mauth

import by.overpas.mauth.core.lock.prompt.DeviceAuthResult
import by.overpas.mauth.feature.lock.LockScreenComponent
import by.overpas.mauth.feature.lock.LockScreenState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeLockScreenComponent : LockScreenComponent {

    override val state: StateFlow<LockScreenState> = MutableStateFlow(
        LockScreenState(isChecking = false),
    )

    override fun onUnlockClick() =
        Unit

    override fun onPromptResult(result: DeviceAuthResult) =
        Unit

    override fun onOpenSettingsClick() =
        Unit
}
