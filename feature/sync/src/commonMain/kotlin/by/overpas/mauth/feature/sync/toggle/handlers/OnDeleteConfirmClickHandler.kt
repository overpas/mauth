package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.sync.SyncCopyDeleter
import by.overpas.mauth.core.sync.SyncSwitch
import by.overpas.mauth.feature.sync.toggle.SyncStateLoader
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Intent
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnDeleteConfirmClickHandler(
    private val copyDeleter: SyncCopyDeleter,
    private val syncSwitch: SyncSwitch,
    private val loader: SyncStateLoader,
) : IntentHandler<State, Message, Action, Label, Intent.OnDeleteConfirmClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnDeleteConfirmClick,
    ) {
        launch {
            safeDispatch(Message.DeletingChanged(isDeleting = true))
            copyDeleter.delete().onSuccess {
                syncSwitch.turnOff()
                loader.load().forEach { message -> safeDispatch(message) }
                safeDispatch(Message.SheetChanged(null))
            }
            safeDispatch(Message.DeletingChanged(isDeleting = false))
        }
    }
}
