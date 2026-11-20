package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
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
internal class OnKeepCopyClickHandler(
    private val syncSwitch: SyncSwitch,
    private val loader: SyncStateLoader,
) : IntentHandler<State, Message, Action, Label, Intent.OnKeepCopyClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnKeepCopyClick,
    ) {
        launch {
            syncSwitch.turnOff()
            loader.load().forEach { message -> safeDispatch(message) }
            safeDispatch(Message.SheetChanged(null))
        }
    }
}
