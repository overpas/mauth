package by.overpas.mauth.core.account.result

import by.overpas.mauth.core.account.result.AccountResultStore.Intent
import by.overpas.mauth.core.account.result.AccountResultStore.Label
import by.overpas.mauth.core.account.result.AccountResultStore.State
import by.overpas.mauth.core.account.result.handlers.PostResultHandler
import by.overpas.mauth.core.arch.mvi.IntentHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

@BindingContainer
abstract class AccountResultBindings {

    @Binds
    internal abstract val DefaultAccountResults.Factory.bind: AccountResults.Factory

    @Binds
    internal abstract val AccountResultStore.Factory.bind: AccountResultStoreFactory

    @Binds
    @IntoMap
    @ClassKey(Intent.Post::class)
    internal abstract val PostResultHandler.bind:
        IntentHandler<State, Nothing, Nothing, Label, Intent>
}
