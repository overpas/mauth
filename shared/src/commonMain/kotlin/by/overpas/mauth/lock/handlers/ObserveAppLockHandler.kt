package by.overpas.mauth.lock.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.lock.RootLockStore.Action
import by.overpas.mauth.lock.RootLockStore.Message
import by.overpas.mauth.lock.RootLockStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class ObserveAppLockHandler(private val appLock: AppLock) :
    ActionHandler<State, Message, Action, Nothing, Action.ObserveAppLock> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Nothing>.handle(
        event: Action.ObserveAppLock,
    ) {
        launch {
            appLock.state.collect { lockState ->
                safeDispatch(Message.AccessBlockedChanged(lockState.isAccessBlocked))
            }
        }
    }
}
