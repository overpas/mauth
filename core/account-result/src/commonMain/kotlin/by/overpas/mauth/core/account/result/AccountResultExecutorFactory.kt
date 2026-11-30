package by.overpas.mauth.core.account.result

import by.overpas.mauth.core.account.result.AccountResultStore.Intent
import by.overpas.mauth.core.account.result.AccountResultStore.Label
import by.overpas.mauth.core.account.result.AccountResultStore.State
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.arch.mvi.DispatchingHandlerExecutor
import by.overpas.mauth.core.arch.mvi.IntentHandler
import com.arkivanov.mvikotlin.core.store.Executor
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlin.reflect.KClass

@Inject
internal class AccountResultExecutorFactory(
    @MainDispatcher
    private val mainDispatcher: CoroutineDispatcher,
    private val intentHandlers:
    Map<KClass<*>, IntentHandler<State, Nothing, Nothing, Label, Intent>>,
) : () -> Executor<Intent, Nothing, State, Nothing, Label> {

    override fun invoke(): Executor<Intent, Nothing, State, Nothing, Label> =
        DispatchingHandlerExecutor(
            executionScope = CoroutineScope(mainDispatcher),
            mainDispatcher = mainDispatcher,
            intentHandlers = intentHandlers,
        )
}
