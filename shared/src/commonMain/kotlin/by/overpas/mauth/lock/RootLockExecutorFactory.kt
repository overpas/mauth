package by.overpas.mauth.lock

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.DispatchingHandlerExecutor
import by.overpas.mauth.di.RootScope
import by.overpas.mauth.lock.RootLockStore.Action
import by.overpas.mauth.lock.RootLockStore.Message
import by.overpas.mauth.lock.RootLockStore.State
import com.arkivanov.mvikotlin.core.store.Executor
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlin.reflect.KClass

@Inject
@SingleIn(RootScope::class)
internal class RootLockExecutorFactory(
    @ComputationDispatcher
    private val computationDispatcher: CoroutineDispatcher,
    @MainDispatcher
    private val mainDispatcher: CoroutineDispatcher,
    private val actionHandlers:
    Map<KClass<*>, ActionHandler<State, Message, Action, Nothing, Action>>,
) : () -> Executor<Nothing, Action, State, Message, Nothing> {

    override fun invoke(): Executor<Nothing, Action, State, Message, Nothing> =
        DispatchingHandlerExecutor(
            executionScope = CoroutineScope(computationDispatcher),
            mainDispatcher = mainDispatcher,
            actionHandlers = actionHandlers,
        )
}
