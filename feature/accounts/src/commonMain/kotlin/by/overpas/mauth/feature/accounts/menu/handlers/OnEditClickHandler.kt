package by.overpas.mauth.feature.accounts.menu.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.Intent
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.Label
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.Message
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnEditClickHandler :
    IntentHandler<State, Message, Nothing, Label, Intent.OnEditClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnEditClick,
    ) {
        val accountId = state.menuAccountId
        if (accountId != null) {
            dispatch(Message.MenuClosed)
            publish(Label.NavigateToEdit(accountId))
        }
    }
}
