package by.overpas.mauth.feature.lock.unlock.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.core.lock.AppLockState
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Action
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Message
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.State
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
                safeDispatch(Message.CheckingChanged(lockState == AppLockState.Checking))
                if (lockState == AppLockState.Locked) {
                    safeForward(Action.CheckScreenLock)
                }
            }
        }
    }
}
