package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.AccountMenuStore.Intent
import by.overpas.mauth.feature.accounts.AccountMenuStore.Label
import by.overpas.mauth.feature.accounts.AccountMenuStore.Message
import by.overpas.mauth.feature.accounts.AccountMenuStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnMenuDismissHandler : IntentHandler<State, Message, Nothing, Label, Intent.OnMenuDismiss> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(event: Intent.OnMenuDismiss) {
        dispatch(Message.MenuClosed)
    }
}
