package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.AccountMenuStore.Intent
import by.overpas.mauth.feature.accounts.AccountMenuStore.Label
import by.overpas.mauth.feature.accounts.AccountMenuStore.Message
import by.overpas.mauth.feature.accounts.AccountMenuStore.State
import by.overpas.mauth.feature.accounts.AccountsNotification
import dev.zacsweers.metro.Inject

@Inject
internal class OnEditClickHandler : IntentHandler<State, Message, Nothing, Label, Intent.OnEditClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(event: Intent.OnEditClick) {
        dispatch(Message.MenuClosed)
        publish(Label.Notify(AccountsNotification.EditComingSoon))
    }
}
