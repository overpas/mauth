package by.overpas.mauth.feature.lock.settings.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.core.lock.ScreenLock
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Intent
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Label
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Message
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnResumeHandler(
    private val appLock: AppLock,
    private val screenLock: ScreenLock,
) : IntentHandler<State, Message, Nothing, Label, Intent.OnResume> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnResume,
    ) {
        val isEnabledAtStart = state.isEnabled
        launch {
            val isEnabledRead = appLock.isOn()
            val hasScreenLock = screenLock.isSet()
            val isEnabledNow = state.isEnabled
            val isEnabled = if (isEnabledNow == isEnabledAtStart) isEnabledRead else isEnabledNow
            safeDispatch(Message.StatusLoaded(isEnabled = isEnabled, hasScreenLock = hasScreenLock))
        }
    }
}
