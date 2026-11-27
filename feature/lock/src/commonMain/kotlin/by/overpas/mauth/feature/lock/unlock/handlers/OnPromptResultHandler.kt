package by.overpas.mauth.feature.lock.unlock.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.core.lock.prompt.DeviceAuthResult
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Action
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Intent
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Message
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnPromptResultHandler(private val appLock: AppLock) :
    IntentHandler<State, Message, Action, Nothing, Intent.OnPromptResult> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Nothing>.handle(
        event: Intent.OnPromptResult,
    ) {
        dispatch(Message.PromptAnswered)
        if (event.result == DeviceAuthResult.Confirmed) {
            appLock.unlock()
        }
    }
}
