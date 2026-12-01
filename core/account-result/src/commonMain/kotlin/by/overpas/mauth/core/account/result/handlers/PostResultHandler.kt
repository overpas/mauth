package by.overpas.mauth.core.account.result.handlers

import by.overpas.mauth.core.account.result.AccountResultStore.Intent
import by.overpas.mauth.core.account.result.AccountResultStore.Label
import by.overpas.mauth.core.account.result.AccountResultStore.State
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import dev.zacsweers.metro.Inject

@Inject
internal class PostResultHandler : IntentHandler<State, Nothing, Nothing, Label, Intent.Post> {

    override fun SafeCoroutineExecutorScope<State, Nothing, Nothing, Label>.handle(
        event: Intent.Post,
    ) {
        publish(Label.Posted(event.result))
    }
}
