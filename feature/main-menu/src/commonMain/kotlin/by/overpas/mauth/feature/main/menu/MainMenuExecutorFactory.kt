package by.overpas.mauth.feature.main.menu

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.arch.mvi.DispatchingHandlerExecutor
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.main.menu.MainMenuStore.Intent
import by.overpas.mauth.feature.main.menu.MainMenuStore.Label
import by.overpas.mauth.feature.main.menu.di.MainMenuScope
import com.arkivanov.mvikotlin.core.store.Executor
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlin.reflect.KClass

@Inject
@SingleIn(MainMenuScope::class)
internal class MainMenuExecutorFactory(
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
    private val intentHandlers: Map<KClass<*>, IntentHandler<Unit, Nothing, Nothing, Label, Intent>>,
) : () -> Executor<Intent, Nothing, Unit, Nothing, Label> {

    override fun invoke(): Executor<Intent, Nothing, Unit, Nothing, Label> =
        DispatchingHandlerExecutor(
            executionScope = CoroutineScope(mainDispatcher),
            mainDispatcher = mainDispatcher,
            intentHandlers = intentHandlers,
        )
}
