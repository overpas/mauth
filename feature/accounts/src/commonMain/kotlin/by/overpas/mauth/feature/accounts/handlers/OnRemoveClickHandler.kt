package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.AccountsStore.Action
import by.overpas.mauth.feature.accounts.AccountsStore.Intent
import by.overpas.mauth.feature.accounts.AccountsStore.Label
import by.overpas.mauth.feature.accounts.AccountsStore.Message
import by.overpas.mauth.feature.accounts.AccountsStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnRemoveClickHandler : IntentHandler<State, Message, Action, Label, Intent.OnRemoveClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(event: Intent.OnRemoveClick) {
        val accountId = state.menuAccountId
        if (accountId != null) {
            dispatch(Message.ConfirmationOpened(accountId))
        }
    }
}
