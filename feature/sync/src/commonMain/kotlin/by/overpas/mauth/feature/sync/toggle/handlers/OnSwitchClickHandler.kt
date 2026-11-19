package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.sync.SyncSheet
import by.overpas.mauth.feature.sync.toggle.SignInStarter
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Intent
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnSwitchClickHandler(private val signInStarter: SignInStarter) :
    IntentHandler<State, Message, Action, Label, Intent.OnSwitchClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnSwitchClick,
    ) {
        if (state.email == null) {
            with(signInStarter) { start(loginHint = null) }
        } else {
            dispatch(Message.SheetChanged(SyncSheet.TurnOff))
        }
    }
}
