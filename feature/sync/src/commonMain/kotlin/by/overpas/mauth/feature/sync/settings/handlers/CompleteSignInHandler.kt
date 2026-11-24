package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.work.SyncRequester
import by.overpas.mauth.feature.sync.settings.GoogleDriveSyncOverviewLoader
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class CompleteSignInHandler(
    private val syncSwitch: SyncSwitch,
    private val syncRequester: SyncRequester,
    private val googleDriveSyncOverviewLoader: GoogleDriveSyncOverviewLoader,
) : ActionHandler<State, Message, Action, Label, Action.CompleteSignIn> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.CompleteSignIn,
    ) {
        dispatch(Message.AccessRefusedChanged(isRefused = event.result.isFailure))
        event.result.onSuccess { account ->
            launch {
                syncSwitch.turnOn(account)
                safeDispatch(Message.OverviewLoaded(googleDriveSyncOverviewLoader.load()))
                syncRequester.runNow()
                safeDispatch(Message.OverviewLoaded(googleDriveSyncOverviewLoader.load()))
            }
        }
    }
}
