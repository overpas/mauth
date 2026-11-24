package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.backup.DriveBackupEraser
import by.overpas.mauth.feature.sync.settings.GoogleDriveSyncOverviewLoader
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Intent
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnDeleteConfirmClickHandler(
    private val driveBackupEraser: DriveBackupEraser,
    private val syncSwitch: SyncSwitch,
    private val googleDriveSyncOverviewLoader: GoogleDriveSyncOverviewLoader,
) : IntentHandler<State, Message, Action, Label, Intent.OnDeleteConfirmClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnDeleteConfirmClick,
    ) {
        launch {
            safeDispatch(Message.DeletingChanged(isDeleting = true))
            val deletion = driveBackupEraser.delete().onSuccess {
                syncSwitch.turnOff()
                safeDispatch(Message.OverviewLoaded(googleDriveSyncOverviewLoader.load()))
                safeDispatch(Message.TurnOffStepChanged(null))
            }
            safeDispatch(Message.DeletingChanged(isDeleting = false))
            deletion.onFailure { safeDispatch(Message.DeletionFailed) }
        }
    }
}
