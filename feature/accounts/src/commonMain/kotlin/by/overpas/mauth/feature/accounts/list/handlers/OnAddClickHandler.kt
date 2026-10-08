package by.overpas.mauth.feature.accounts.list.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.list.AccountListStore.Action
import by.overpas.mauth.feature.accounts.list.AccountListStore.Intent
import by.overpas.mauth.feature.accounts.list.AccountListStore.Label
import by.overpas.mauth.feature.accounts.list.AccountListStore.Message
import by.overpas.mauth.feature.accounts.list.AccountListStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnAddClickHandler : IntentHandler<State, Message, Action, Label, Intent.OnAddClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(event: Intent.OnAddClick) {
        publish(Label.NavigateToAddManually)
    }
}
