package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.overview.SyncOverviewReader
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Intent
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnKeepBackupClickHandler(
    private val syncSwitch: SyncSwitch,
    private val syncOverviewReader: SyncOverviewReader,
) : IntentHandler<State, Message, Action, Label, Intent.OnKeepBackupClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnKeepBackupClick,
    ) {
        launch {
            syncSwitch.turnOff()
            safeDispatch(Message.OverviewLoaded(syncOverviewReader.read()))
            safeDispatch(Message.TurnOffStepChanged(null))
        }
    }
}
