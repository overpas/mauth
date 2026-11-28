package by.overpas.mauth.feature.accounts.list

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.DispatchingHandlerExecutor
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.accounts.di.AccountsScope
import by.overpas.mauth.feature.accounts.list.AccountListStore.Action
import by.overpas.mauth.feature.accounts.list.AccountListStore.Intent
import by.overpas.mauth.feature.accounts.list.AccountListStore.Label
import by.overpas.mauth.feature.accounts.list.AccountListStore.Message
import by.overpas.mauth.feature.accounts.list.AccountListStore.State
import com.arkivanov.mvikotlin.core.store.Executor
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlin.reflect.KClass

@Inject
@SingleIn(AccountsScope::class)
internal class AccountListExecutorFactory(
    @ComputationDispatcher
    private val computationDispatcher: CoroutineDispatcher,
    @MainDispatcher
    private val mainDispatcher: CoroutineDispatcher,
    private val intentHandlers:
    Map<KClass<*>, IntentHandler<State, Message, Action, Label, Intent>>,
    private val actionHandlers:
    Map<KClass<*>, ActionHandler<State, Message, Action, Label, Action>>,
) : () -> Executor<Intent, Action, State, Message, Label> {

    override fun invoke(): Executor<Intent, Action, State, Message, Label> =
        DispatchingHandlerExecutor(
            executionScope = CoroutineScope(computationDispatcher),
            mainDispatcher = mainDispatcher,
            intentHandlers = intentHandlers,
            actionHandlers = actionHandlers,
        )
}
