package by.overpas.mauth.lock.handlers

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.lock.RootLockStore.Action
import by.overpas.mauth.lock.RootLockStore.Message
import by.overpas.mauth.lock.RootLockStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch

@Inject
internal class ObserveAppLockHandler(
    private val appLock: AppLock,
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
) : ActionHandler<State, Message, Action, Nothing, Action.ObserveAppLock> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Nothing>.handle(
        event: Action.ObserveAppLock,
    ) {
        launch(mainDispatcher) {
            appLock.state.collect { lockState ->
                safeDispatch(Message.AppHiddenChanged(lockState.isAppHidden))
            }
        }
    }
}
