package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.backup.DriveBackupEraser
import by.overpas.mauth.core.sync.overview.SyncOverviewReader
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Intent
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch
import kotlin.time.Instant

@Inject
internal class OnDeleteConfirmClickHandler(
    private val driveBackupEraser: DriveBackupEraser,
    private val syncSwitch: SyncSwitch,
    private val syncOverviewReader: SyncOverviewReader,
    private val currentTime: () -> Instant,
) : IntentHandler<State, Message, Action, Label, Intent.OnDeleteConfirmClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnDeleteConfirmClick,
    ) {
        launch {
            safeDispatch(Message.DeletingChanged(isDeleting = true))
            val deletion = driveBackupEraser.delete().onSuccess {
                syncSwitch.turnOff()
                safeDispatch(Message.OverviewLoaded(syncOverviewReader.read(), currentTime()))
                safeDispatch(Message.TurnOffStepChanged(null))
            }
            safeDispatch(Message.DeletingChanged(isDeleting = false))
            deletion.onFailure { safeDispatch(Message.DeletionFailed) }
        }
    }
}
