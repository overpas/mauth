package by.overpas.mauth.feature.add.importing.session

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.DispatchingHandlerExecutor
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.add.importing.di.ImportScope
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Action
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Intent
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import com.arkivanov.mvikotlin.core.store.Executor
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlin.reflect.KClass

@Inject
@SingleIn(ImportScope::class)
internal class ImportSessionExecutorFactory(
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
