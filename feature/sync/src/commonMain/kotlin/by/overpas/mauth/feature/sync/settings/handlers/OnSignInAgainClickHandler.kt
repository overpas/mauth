package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Intent
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnSignInAgainClickHandler :
    IntentHandler<State, Message, Action, Label, Intent.OnSignInAgainClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnSignInAgainClick,
    ) {
        forward(Action.StartSignIn(loginHint = state.overview?.account))
    }
}
