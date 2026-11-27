package by.overpas.mauth.feature.lock.unlock.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.ScreenLock
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Action
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Message
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class RefreshHandler(private val screenLock: ScreenLock) :
    ActionHandler<State, Message, Action, Nothing, Action.Refresh> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Nothing>.handle(
        event: Action.Refresh,
    ) {
        val hasScreenLock = screenLock.isSet()
        dispatch(Message.ScreenLockChanged(hasScreenLock))
        if (hasScreenLock && !state.isPromptRequested) {
            dispatch(Message.PromptRequested)
        }
    }
}
