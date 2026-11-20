package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.sync.toggle.SyncStateLoader
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.minutes

@Inject
internal class ObserveHandler(private val loader: SyncStateLoader) :
    ActionHandler<State, Message, Action, Label, Action.Observe> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.Observe,
    ) {
        launch {
            while (true) {
                delay(1.minutes)
                safeDispatch(loader.statusChanged(state.status))
            }
        }
    }
}
