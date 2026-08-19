package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.dispatchingHandlerExecutor
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.di.AddManualScope
import com.arkivanov.mvikotlin.core.store.Executor
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlin.reflect.KClass

@Inject
@SingleIn(AddManualScope::class)
internal class AddManualExecutorFactory(
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
    private val intentHandlers: Map<KClass<*>, IntentHandler<State, Message, Nothing, Label, Intent>>,
) : () -> Executor<Intent, Nothing, State, Message, Label> {

    override fun invoke(): Executor<Intent, Nothing, State, Message, Label> =
        dispatchingHandlerExecutor(
            executionScope = CoroutineScope(mainDispatcher),
            mainDispatcher = mainDispatcher,
            intentHandlers = intentHandlers,
        )
}
