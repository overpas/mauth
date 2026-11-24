package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.backup.DriveBackupRepository
import by.overpas.mauth.feature.sync.toggle.SyncOverviewLoader
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Intent
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnDeleteConfirmClickHandler(
    private val driveBackupRepository: DriveBackupRepository,
    private val syncSwitch: SyncSwitch,
    private val syncOverviewLoader: SyncOverviewLoader,
) : IntentHandler<State, Message, Action, Label, Intent.OnDeleteConfirmClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnDeleteConfirmClick,
    ) {
        launch {
            safeDispatch(Message.DeletingChanged(isDeleting = true))
            val deletion = driveBackupRepository.delete().onSuccess {
                syncSwitch.turnOff()
                safeDispatch(Message.OverviewLoaded(syncOverviewLoader.load()))
                safeDispatch(Message.SheetChanged(null))
            }
            safeDispatch(Message.DeletingChanged(isDeleting = false))
            deletion.onFailure { safeDispatch(Message.DeletionFailed) }
        }
    }
}
