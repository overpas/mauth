package by.overpas.mauth.feature.lock.unlock.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.screen.ScreenLock
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Action
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Intent
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Message
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnOpenSettingsClickHandler(private val screenLock: ScreenLock) :
    IntentHandler<State, Message, Action, Nothing, Intent.OnOpenSettingsClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Nothing>.handle(
        event: Intent.OnOpenSettingsClick,
    ) {
        screenLock.openSettings()
    }
}
