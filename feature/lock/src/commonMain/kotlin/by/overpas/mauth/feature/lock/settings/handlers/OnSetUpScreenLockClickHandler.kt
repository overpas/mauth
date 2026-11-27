package by.overpas.mauth.feature.lock.settings.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.ScreenLock
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Intent
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Label
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Message
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnSetUpScreenLockClickHandler(private val screenLock: ScreenLock) :
    IntentHandler<State, Message, Nothing, Label, Intent.OnSetUpScreenLockClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnSetUpScreenLockClick,
    ) {
        screenLock.openSettings()
    }
}
