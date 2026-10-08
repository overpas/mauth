package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.platform.SecureClipboard
import by.overpas.mauth.feature.accounts.AccountListStore.Action
import by.overpas.mauth.feature.accounts.AccountListStore.Intent
import by.overpas.mauth.feature.accounts.AccountListStore.Label
import by.overpas.mauth.feature.accounts.AccountListStore.Message
import by.overpas.mauth.feature.accounts.AccountListStore.State
import by.overpas.mauth.feature.accounts.AccountsNotification
import dev.zacsweers.metro.Inject

@Inject
internal class OnAccountClickHandler(private val secureClipboard: SecureClipboard) :
    IntentHandler<State, Message, Action, Label, Intent.OnAccountClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(event: Intent.OnAccountClick) {
        val account = state.items.find { item -> item.id == event.accountId }
        if (account != null) {
            secureClipboard.copy(account.code)
            if (!secureClipboard.hasSystemConfirmation) {
                publish(Label.Notify(AccountsNotification.CodeCopied(account.title)))
            }
        }
    }
}
