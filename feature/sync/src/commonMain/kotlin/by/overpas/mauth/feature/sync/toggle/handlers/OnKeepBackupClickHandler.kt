package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.feature.sync.toggle.SyncOverviewLoader
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Intent
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnKeepBackupClickHandler(
    private val syncSwitch: SyncSwitch,
    private val syncOverviewLoader: SyncOverviewLoader,
) : IntentHandler<State, Message, Action, Label, Intent.OnKeepBackupClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnKeepBackupClick,
    ) {
        launch {
            syncSwitch.turnOff()
            safeDispatch(Message.OverviewLoaded(syncOverviewLoader.load()))
            safeDispatch(Message.SheetChanged(null))
        }
    }
}
