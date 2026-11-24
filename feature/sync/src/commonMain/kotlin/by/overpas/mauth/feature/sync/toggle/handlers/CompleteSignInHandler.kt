package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.work.SyncRequester
import by.overpas.mauth.feature.sync.toggle.SyncOverviewLoader
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class CompleteSignInHandler(
    private val syncSwitch: SyncSwitch,
    private val syncRequester: SyncRequester,
    private val syncOverviewLoader: SyncOverviewLoader,
) : ActionHandler<State, Message, Action, Label, Action.CompleteSignIn> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.CompleteSignIn,
    ) {
        dispatch(Message.AccessRefusedChanged(isRefused = event.result.isFailure))
        event.result.onSuccess { account ->
            launch {
                syncSwitch.turnOn(account)
                safeDispatch(Message.OverviewLoaded(syncOverviewLoader.load()))
                syncRequester.runNow()
                safeDispatch(Message.OverviewLoaded(syncOverviewLoader.load()))
            }
        }
    }
}
