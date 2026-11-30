package by.overpas.mauth.feature.lock.unlock

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.DispatchingHandlerExecutor
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.lock.di.LockScreenScope
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Action
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Intent
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Message
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.State
import com.arkivanov.mvikotlin.core.store.Executor
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlin.reflect.KClass

@Inject
@SingleIn(LockScreenScope::class)
internal class LockScreenExecutorFactory(
    @ComputationDispatcher
    private val computationDispatcher: CoroutineDispatcher,
    @MainDispatcher
    private val mainDispatcher: CoroutineDispatcher,
    private val intentHandlers:
    Map<KClass<*>, IntentHandler<State, Message, Action, Nothing, Intent>>,
    private val actionHandlers:
    Map<KClass<*>, ActionHandler<State, Message, Action, Nothing, Action>>,
) : () -> Executor<Intent, Action, State, Message, Nothing> {

    override fun invoke(): Executor<Intent, Action, State, Message, Nothing> =
        DispatchingHandlerExecutor(
            executionScope = CoroutineScope(computationDispatcher),
            mainDispatcher = mainDispatcher,
            intentHandlers = intentHandlers,
            actionHandlers = actionHandlers,
        )
}
