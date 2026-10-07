package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.AccountsStore.Action
import by.overpas.mauth.feature.accounts.AccountsStore.Intent
import by.overpas.mauth.feature.accounts.AccountsStore.Label
import by.overpas.mauth.feature.accounts.AccountsStore.Message
import by.overpas.mauth.feature.accounts.AccountsStore.State
import by.overpas.mauth.feature.accounts.AccountsToast
import dev.zacsweers.metro.Inject

@Inject
internal class OnEditClickHandler : IntentHandler<State, Message, Action, Label, Intent.OnEditClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(event: Intent.OnEditClick) {
        dispatch(Message.MenuClosed)
        showToast(AccountsToast.EditComingSoon)
    }
}
