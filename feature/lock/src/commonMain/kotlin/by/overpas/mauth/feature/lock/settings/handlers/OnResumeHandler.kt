package by.overpas.mauth.feature.lock.settings.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.LockSettings
import by.overpas.mauth.core.lock.ScreenLock
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Intent
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Label
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Message
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnResumeHandler(
    private val lockSettings: LockSettings,
    private val screenLock: ScreenLock,
) : IntentHandler<State, Message, Nothing, Label, Intent.OnResume> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnResume,
    ) {
        launch {
            safeDispatch(
                Message.StatusLoaded(
                    isEnabled = lockSettings.isEnabled().getOrDefault(true),
                    hasScreenLock = screenLock.isSet(),
                ),
            )
        }
    }
}
