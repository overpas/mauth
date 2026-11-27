package by.overpas.mauth.feature.lock.settings.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.core.lock.DeviceAuthResult
import by.overpas.mauth.core.lock.LockSettings
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Intent
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Label
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Message
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnPromptResultHandler(
    private val lockSettings: LockSettings,
    private val appLock: AppLock,
) : IntentHandler<State, Message, Nothing, Label, Intent.OnPromptResult> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnPromptResult,
    ) {
        dispatch(Message.PromptAnswered)
        if (event.result == DeviceAuthResult.Confirmed) {
            val isEnabled = !state.isEnabled
            launch {
                lockSettings.setEnabled(isEnabled).onSuccess {
                    appLock.onEnabledChanged(isEnabled)
                    safeDispatch(Message.EnabledChanged(isEnabled))
                }
            }
        }
    }
}
