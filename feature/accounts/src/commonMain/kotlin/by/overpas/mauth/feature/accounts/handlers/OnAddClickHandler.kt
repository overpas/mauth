package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.AccountListStore.Action
import by.overpas.mauth.feature.accounts.AccountListStore.Intent
import by.overpas.mauth.feature.accounts.AccountListStore.Label
import by.overpas.mauth.feature.accounts.AccountListStore.Message
import by.overpas.mauth.feature.accounts.AccountListStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnAddClickHandler : IntentHandler<State, Message, Action, Label, Intent.OnAddClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(event: Intent.OnAddClick) {
        publish(Label.NavigateToAddManually)
    }
}
