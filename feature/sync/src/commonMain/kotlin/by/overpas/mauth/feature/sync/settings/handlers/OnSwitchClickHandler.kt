package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.sync.TurnOffStep
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Intent
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnSwitchClickHandler :
    IntentHandler<State, Message, Action, Label, Intent.OnSwitchClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnSwitchClick,
    ) {
        if (state.overview?.account == null) {
            forward(Action.StartSignIn(loginHint = null))
        } else {
            dispatch(Message.TurnOffStepChanged(TurnOffStep.ChooseBackupFate))
        }
    }
}
